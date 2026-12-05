package mcjty.hazardous;

import mcjty.hazardous.commands.ModCommands;
import mcjty.hazardous.data.CustomRegistries;
import mcjty.hazardous.data.HazardManager;
import mcjty.hazardous.data.PlayerHazardData;
import mcjty.hazardous.data.PlayerHazardDataDispatcher;
import mcjty.hazardous.data.objects.EffectEntry;
import mcjty.hazardous.data.objects.HazardType;
import mcjty.hazardous.items.GasmaskItem;
import mcjty.hazardous.network.PacketPlayerDose;
import mcjty.hazardous.network.PacketRadiationAtPos;
import mcjty.hazardous.network.PacketResistancePillStatus;
import mcjty.hazardous.setup.Config;
import mcjty.hazardous.setup.HazardAttributes;
import mcjty.hazardous.setup.Messages;
import mcjty.hazardous.setup.Registration;
import mcjty.hazardous.setup.TimedAttributeEffects;
import mcjty.lib.varia.Tools;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EventHandlers {

    private static final Map<HazardTickKey, Long> LAST_HAZARD_APPLICATION_TIMES = new HashMap<>();

    public static void commandRegister(RegisterCommandsEvent event) {
        ModCommands.register(event.getDispatcher());
    }

    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.isEndConquered()) {
            return;
        }
        int duration = Config.RESPAWN_HAZARD_IMMUNITY_TICKS.get();
        if (duration <= 0) {
            return;
        }
        event.getEntity().addEffect(new MobEffectInstance(Registration.HAZARD_IMMUNITY, duration, 0, false, false, false));
        clearPlayerHazardApplicationTimes(event.getEntity().getUUID());
    }

    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        clearPlayerHazardApplicationTimes(event.getEntity().getUUID());
    }

    public static void onPlayerTickEvent(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Level level = player.level();
        long gameTime = level.getGameTime();
        int workInterval = Math.max(1, Config.PLAYER_TICK_WORK_INTERVAL.get());
        if (gameTime % workInterval != 0) {
            return;
        }

        Registry<HazardType> types = Tools.getRegistryAccess(level).registryOrThrow(CustomRegistries.HAZARD_TYPE_REGISTRY_KEY);
        Registry<EffectEntry> effectEntries = Tools.getRegistryAccess(level).registryOrThrow(CustomRegistries.EFFECT_ENTRY_REGISTRY_KEY);

        PlayerHazardDataDispatcher.getPlayerHazardData(player).ifPresent(store -> {
            boolean hadTrackedPills = !store.getResistancePillAttributeIds().isEmpty();
            TimedAttributeEffects.syncPlayer(player, store, gameTime);
            Map<ResourceLocation, PlayerHazardData.ResistancePillStatus> pillStatuses = store.getActiveResistancePillStatuses(gameTime);
            if (isHazardImmune(player)) {
                Messages.sendToPlayer(new PacketRadiationAtPos(Map.of()), player);
                if (hadTrackedPills || !pillStatuses.isEmpty()) {
                    Messages.sendToPlayer(new PacketResistancePillStatus(pillStatuses), player);
                }
                return;
            }
            boolean respawnHazardImmune = hasRespawnHazardImmunity(player);
            boolean clientNeedsUpdate = false;
            Map<ResourceLocation, Double> effectiveExposureForClient = new HashMap<>();
            for (HazardType type : types) {
                ResourceLocation typeId = types.getKey(type);
                if (typeId == null || !Config.isHazardTypeEnabled(typeId)) {
                    continue;
                }
                int intervalTicks = Math.max(1, type.exposure().applyIntervalTicks());
                HazardTickKey tickKey = new HazardTickKey(player.getUUID(), typeId);
                Long lastApplicationTime = LAST_HAZARD_APPLICATION_TIMES.get(tickKey);
                if (lastApplicationTime != null) {
                    long elapsed = gameTime - lastApplicationTime;
                    if (elapsed < intervalTicks) {
                        // Skip dose and effect handling this tick for this hazard type
                        continue;
                    }
                }
                LAST_HAZARD_APPLICATION_TIMES.put(tickKey, gameTime);

                clientNeedsUpdate = true;

                double input = HazardManager.getHazardValue(type, level, player);
                if (!respawnHazardImmune) {
                    input = GasmaskItem.applyProtectionAndDamage(player, typeId, input);
                    input = HazardAttributes.applyResistance(player, typeId, type, input);
                }
                effectiveExposureForClient.put(typeId, input);
                if (respawnHazardImmune) {
                    continue;
                }
                double current = store.getDose(typeId);
                double value = type.exposure().calculate(input, current);
                store.setDose(typeId, value);

                for (ResourceLocation effectId : type.effects()) {
                    EffectEntry effect = effectEntries.get(effectId);
                    if (effect == null) {
                        continue;
                    }
                    // Evaluate trigger with the current dose value and apply action if it fires
                    if (effect.trigger().shouldTrigger(value, player.getRandom())) {
                        double factor = effect.trigger().factor(value);
                        effect.action().apply(player, value, factor);
                    }
                }
            }
            if (clientNeedsUpdate) {
                Map<ResourceLocation, Double> forClient = new HashMap<>();
                Map<ResourceLocation, Double> doseForClient = new HashMap<>();
                for (HazardType type : types) {
                    ResourceLocation typeId = types.getKey(type);
                    if (typeId == null || !Config.isHazardTypeEnabled(typeId)) {
                        continue;
                    }
                    forClient.put(typeId, effectiveExposureForClient.getOrDefault(typeId, HazardManager.getLastCachedValue(typeId, level)));
                    doseForClient.put(typeId, store.getDose(typeId));
                }
                Messages.sendToPlayer(new PacketRadiationAtPos(forClient),  player);
                Messages.sendToPlayer(new PacketPlayerDose(doseForClient), player);
            }
            if (clientNeedsUpdate || hadTrackedPills || !pillStatuses.isEmpty()) {
                Messages.sendToPlayer(new PacketResistancePillStatus(pillStatuses), player);
            }
        });
    }

    private static boolean isHazardImmune(Player player) {
        return player.isCreative() || player.isSpectator();
    }

    private static boolean hasRespawnHazardImmunity(Player player) {
        return player.hasEffect(Registration.HAZARD_IMMUNITY);
    }

    private static void clearPlayerHazardApplicationTimes(UUID playerId) {
        LAST_HAZARD_APPLICATION_TIMES.keySet().removeIf(key -> key.playerId().equals(playerId));
    }

    private record HazardTickKey(UUID playerId, ResourceLocation typeId) {
    }
}
