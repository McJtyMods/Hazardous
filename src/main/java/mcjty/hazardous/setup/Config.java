package mcjty.hazardous.setup;

import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.v5.ModConfigEvents;
import mcjty.hazardous.Hazardous;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public class Config {

    private static final String CATEGORY_GENERAL = "general";
    private static final String CATEGORY_CLIENT = "client";

    public static ModConfigSpec.ConfigValue<List<? extends String>> ENABLED_HAZARD_TYPES;
    public static ModConfigSpec.ConfigValue<List<? extends String>> ENABLED_HAZARD_SOURCES;
    public static ModConfigSpec.IntValue PLAYER_TICK_WORK_INTERVAL;
    public static ModConfigSpec.IntValue RESPAWN_HAZARD_IMMUNITY_TICKS;
    public static ModConfigSpec.IntValue RADIATION_PURIFIER_MAX_ENERGY;
    public static ModConfigSpec.IntValue RADIATION_PURIFIER_ENERGY_PER_TICK;
    public static ModConfigSpec.IntValue RADIATION_PURIFIER_RADIUS;
    public static ModConfigSpec.IntValue RADIATION_PURIFIER_PLAYER_SCAN_INTERVAL;
    public static ModConfigSpec.ConfigValue<String> GASMASK_PROTECTED_TYPE;
    public static ModConfigSpec.DoubleValue GASMASK_PROTECTION_LEVEL;
    public static ModConfigSpec.IntValue GASMASK_FILTER_RESTORE;
    public static ModConfigSpec.ConfigValue<String> PILLS_ATTRIBUTE;
    public static ModConfigSpec.DoubleValue PILLS_DOSE_HEAL;
    public static ModConfigSpec.ConfigValue<String> RESISTANCE_PILLS_ATTRIBUTE;
    public static ModConfigSpec.DoubleValue RESISTANCE_PILLS_AMOUNT;
    public static ModConfigSpec.IntValue RESISTANCE_PILLS_DURATION_TICKS;
    public static ModConfigSpec.IntValue RESISTANCE_PILLS_MAX_STACKS;
    public static ModConfigSpec.ConfigValue<String> GEIGER_DISPLAY_HAZARD_TYPE;
    public static ModConfigSpec.DoubleValue GEIGER_MAX_RADIATION;
    public static ModConfigSpec.DoubleValue GEIGER_MEDIUM_THRESSHOLD;
    public static ModConfigSpec.DoubleValue GEIGER_HIGH_TRESSHOLD;
    public static ModConfigSpec.DoubleValue GEIGER_SOUND_MEDIUM_MIN_RADIATION;
    public static ModConfigSpec.DoubleValue GEIGER_SOUND_HIGH_MIN_RADIATION;
    public static ModConfigSpec.DoubleValue GEIGER_SOUND_VOLUME;
    public static ModConfigSpec.DoubleValue GEIGER_NEEDLE_JITTER_ANGLE;
    public static ModConfigSpec.DoubleValue GEIGER_NEEDLE_JITTER_SPEED;
    public static ModConfigSpec.ConfigValue<String> GEIGER_HUD_ANCHOR;
    public static ModConfigSpec.DoubleValue GEIGER_HUD_SCALE;
    public static ModConfigSpec.IntValue GEIGER_HUD_OFFSET_X;
    public static ModConfigSpec.IntValue GEIGER_HUD_OFFSET_Y;
    public static ModConfigSpec.ConfigValue<String> DOSIMETER_DISPLAY_RESOURCE;
    public static ModConfigSpec.DoubleValue DOSIMETER_MAX_DOSE;
    public static ModConfigSpec.DoubleValue DOSIMETER_MEDIUM_DOSE;
    public static ModConfigSpec.DoubleValue DOSIMETER_HIGH_DOSE;
    public static ModConfigSpec.DoubleValue DOSIMETER_ICON_SHAKE_MEDIUM_DISTANCE;
    public static ModConfigSpec.DoubleValue DOSIMETER_ICON_SHAKE_MAX_DISTANCE;
    public static ModConfigSpec.DoubleValue DOSIMETER_ICON_SHAKE_SPEED;
    public static ModConfigSpec.DoubleValue MASTER_SOUND_VOLUME;
    public static ModConfigSpec.DoubleValue GASMASK_BREATHING_VOLUME;
    public static ModConfigSpec.DoubleValue GASMASK_CHOKING_REMAINING_DURABILITY;
    public static ModConfigSpec.DoubleValue FILTER_REPLENISH_VOLUME;
    public static ModConfigSpec.ConfigValue<String> DOSIMETER_HUD_ANCHOR;
    public static ModConfigSpec.DoubleValue DOSIMETER_HUD_SCALE;
    public static ModConfigSpec.IntValue DOSIMETER_HUD_OFFSET_X;
    public static ModConfigSpec.IntValue DOSIMETER_HUD_OFFSET_Y;
    public static ModConfigSpec.BooleanValue RESISTANCE_PILLS_HUD_ENABLED;
    public static ModConfigSpec.ConfigValue<String> RESISTANCE_PILLS_HUD_ANCHOR;
    public static ModConfigSpec.DoubleValue RESISTANCE_PILLS_HUD_SCALE;
    public static ModConfigSpec.IntValue RESISTANCE_PILLS_HUD_OFFSET_X;
    public static ModConfigSpec.IntValue RESISTANCE_PILLS_HUD_OFFSET_Y;
    public static ModConfigSpec.BooleanValue CURIOS_HEAD_OVERRIDE_HELMET_RENDER;
    public static ModConfigSpec.BooleanValue HIDE_HAZARD_IMMUNITY_EFFECT;

    private static final List<String> DEFAULT_ENABLED_HAZARD_TYPES = List.of();
    private static final List<String> DEFAULT_ENABLED_HAZARD_SOURCES = List.of();

    private static volatile Set<Identifier> enabledHazardTypes = null;
    private static volatile Set<Identifier> enabledHazardSources = null;

    public static void register() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("General settings").push(CATEGORY_GENERAL);

        ENABLED_HAZARD_TYPES = builder
                .comment("List of hazard type ids that are enabled. Only these will be used in the game")
                .defineList("enabledHazardTypes", DEFAULT_ENABLED_HAZARD_TYPES, s -> s instanceof String);
        ENABLED_HAZARD_SOURCES = builder
                .comment("List of hazard source ids that are enabled. Only these will be used in the game")
                .defineList("enabledHazardSources", DEFAULT_ENABLED_HAZARD_SOURCES, s -> s instanceof String);
        PLAYER_TICK_WORK_INTERVAL = builder
                .comment("Only run the expensive player hazard calculation once every N server ticks")
                .defineInRange("playerTickWorkInterval", 5, 1, 20 * 60);
        RESPAWN_HAZARD_IMMUNITY_TICKS = builder
                .comment("Duration in ticks of hazard immunity applied after respawning from death (20 ticks = 1 second). Set to 0 to disable")
                .defineInRange("respawnHazardImmunityTicks", 20 * 60, 0, 20 * 60 * 60);
        RADIATION_PURIFIER_MAX_ENERGY = builder
                .comment("Maximum Forge Energy stored by a Radiation Purifier")
                .defineInRange("radiationPurifierMaxEnergy", 100_000, 1, Integer.MAX_VALUE);
        RADIATION_PURIFIER_ENERGY_PER_TICK = builder
                .comment("Forge Energy consumed by a formed Radiation Purifier every tick")
                .defineInRange("radiationPurifierEnergyPerTick", 50, 0, Integer.MAX_VALUE);
        RADIATION_PURIFIER_RADIUS = builder
                .comment("Radius in blocks in which an active Radiation Purifier grants hazard immunity")
                .defineInRange("radiationPurifierRadius", 50, 0, 1_024);
        RADIATION_PURIFIER_PLAYER_SCAN_INTERVAL = builder
                .comment("How often an active Radiation Purifier searches for nearby players, in ticks")
                .defineInRange("radiationPurifierPlayerScanInterval", 20, 1, 20 * 60);
        GASMASK_PROTECTED_TYPE = builder
                .comment("Hazard type id the gasmask protects against. Leave empty to disable protection")
                .define("gasmaskProtectedType", Hazardous.MODID + ":radioactive_type");
        GASMASK_PROTECTION_LEVEL = builder
                .comment("Fraction of input exposure blocked by a usable gasmask (0.0 - 1.0)")
                .defineInRange("gasmaskProtectionLevel", 0.75, 0.0, 1.0);
        GASMASK_FILTER_RESTORE = builder
                .comment("Durability restored when using a filter on a gasmask (right-click or crafting)")
                .defineInRange("gasmaskFilterRestore", 250, 1, 1_000_000);
        PILLS_ATTRIBUTE = builder
                .comment("Attribute id used by pills to choose which hazard dose to heal. Leave empty to disable")
                .define("pillsAttribute", Hazardous.MODID + ":radioactive_type_resistance");
        PILLS_DOSE_HEAL = builder
                .comment("Dose removed from accumulated personal hazard dose entries linked to the configured pills attribute")
                .defineInRange("pillsDoseHeal", 20.0, 0.0, 1_000_000.0);
        RESISTANCE_PILLS_ATTRIBUTE = builder
                .comment("Attribute id granted by anti-rad pills. Leave empty to disable")
                .define("resistancePillsAttribute", Hazardous.MODID + ":radioactive_type_resistance");
        RESISTANCE_PILLS_AMOUNT = builder
                .comment("Amount added to the configured attribute each time anti-rad pills are eaten")
                .defineInRange("resistancePillsAmount", 0.1, 0.0, 1.0);
        RESISTANCE_PILLS_DURATION_TICKS = builder
                .comment("Duration in ticks for the temporary anti-rad pill resistance bonus (20 ticks = 1 second)")
                .defineInRange("resistancePillsDurationTicks", 12000, 0, 1_000_000);
        RESISTANCE_PILLS_MAX_STACKS = builder
                .comment("Maximum number of simultaneous anti-rad pill stacks for the configured attribute. Set to 0 for unlimited")
                .defineInRange("resistancePillsMaxStacks", 0, 0, 1_000_000);

        builder.pop();
        ConfigRegistry.INSTANCE.register(Hazardous.MODID, ModConfig.Type.SERVER, builder.build());

        ModConfigSpec.Builder clientBuilder = new ModConfigSpec.Builder();
        clientBuilder.comment("Client settings").push(CATEGORY_CLIENT);

        GEIGER_DISPLAY_HAZARD_TYPE = clientBuilder
                .comment("Hazard type id from client radiation data to display on the geiger dial (example: hazardous:radioactive_type). Leave empty to disable")
                .define("geigerDisplayHazardType", Hazardous.MODID + ":radioactive_type");
        GEIGER_MAX_RADIATION = clientBuilder
                .comment("Value treated as 100% dial fill")
                .defineInRange("geigerMaxRadiation", 100.0, 0.0001, 1_000_000.0);
        GEIGER_MEDIUM_THRESSHOLD = clientBuilder
                .comment("Radiation threshold where geiger pointer enters the yellow segment")
                .defineInRange("geigerMediumThresshold", 33.3, 0.0, 1_000_000.0);
        GEIGER_HIGH_TRESSHOLD = clientBuilder
                .comment("Radiation threshold where geiger pointer enters the red segment")
                .defineInRange("geigerHighTresshold", 66.6, 0.0, 1_000_000.0);
        GEIGER_SOUND_MEDIUM_MIN_RADIATION = clientBuilder
                .comment("Minimum displayed radiation required to play the medium geiger loop")
                .defineInRange("geigerSoundMediumMinRadiation", 1.0, 0.0, 1_000_000.0);
        GEIGER_SOUND_HIGH_MIN_RADIATION = clientBuilder
                .comment("Minimum displayed radiation required to switch from medium to high geiger loop")
                .defineInRange("geigerSoundHighMinRadiation", 25.0, 0.0, 1_000_000.0);
        GEIGER_SOUND_VOLUME = clientBuilder
                .comment("Volume multiplier for geiger loops")
                .defineInRange("geigerSoundVolume", 0.8, 0.0, 1.0);
        GEIGER_NEEDLE_JITTER_ANGLE = clientBuilder
                .comment("Maximum angle in degrees for geiger needle jitter when radiation is present")
                .defineInRange("geigerNeedleJitterAngle", 1.8, 0.0, 10.0);
        GEIGER_NEEDLE_JITTER_SPEED = clientBuilder
                .comment("Speed multiplier for geiger needle jitter animation")
                .defineInRange("geigerNeedleJitterSpeed", 1.1, 0.1, 10.0);
        GEIGER_HUD_ANCHOR = clientBuilder
                .comment("HUD anchor: top_left, top_center, top_right, center_left, center_right, bottom_left, bottom_center, bottom_right")
                .define("geigerHudAnchor", "top_right");
        GEIGER_HUD_SCALE = clientBuilder
                .comment("Scale factor for the geiger HUD (1.0 = normal, 2.0 = twice as large, 0.5 = half size)")
                .defineInRange("geigerHudScale", 1.0, 0.1, 10.0);
        GEIGER_HUD_OFFSET_X = clientBuilder
                .comment("Horizontal HUD offset from anchor in pixels")
                .defineInRange("geigerHudOffsetX", 8, -5000, 5000);
        GEIGER_HUD_OFFSET_Y = clientBuilder
                .comment("Vertical HUD offset from anchor in pixels")
                .defineInRange("geigerHudOffsetY", 8, -5000, 5000);
        DOSIMETER_DISPLAY_RESOURCE = clientBuilder
                .comment("Resource location from player dose data to display on the dosimeter (example: hazardous:radioactive_type). Leave empty to display sum of all dose entries")
                .define("dosimeterDisplayResource", Hazardous.MODID + ":radioactive_type");
        DOSIMETER_MAX_DOSE = clientBuilder
                .comment("Dose value treated as 100% dosimeter bar fill")
                .defineInRange("dosimeterMaxDose", 20.0, 0.0001, 1_000_000.0);
        DOSIMETER_MEDIUM_DOSE = clientBuilder
                .comment("Dose threshold where dosimeter bar changes from green to yellow/orange")
                .defineInRange("dosimeterMediumDose", 3.0, 0.0, 1_000_000.0);
        DOSIMETER_HIGH_DOSE = clientBuilder
                .comment("Dose threshold where dosimeter bar changes from yellow/orange to red")
                .defineInRange("dosimeterHighDose", 6.0, 0.0, 1_000_000.0);
        DOSIMETER_ICON_SHAKE_MEDIUM_DISTANCE = clientBuilder
                .comment("Maximum dosimeter radiation icon shake offset in texture pixels once the medium dose threshold is reached")
                .defineInRange("dosimeterIconShakeMediumDistance", 0.35, 0.0, 10.0);
        DOSIMETER_ICON_SHAKE_MAX_DISTANCE = clientBuilder
                .comment("Maximum dosimeter radiation icon shake offset in texture pixels once the max dose threshold is reached")
                .defineInRange("dosimeterIconShakeMaxDistance", 1.1, 0.0, 10.0);
        DOSIMETER_ICON_SHAKE_SPEED = clientBuilder
                .comment("Speed multiplier for dosimeter radiation icon shake animation")
                .defineInRange("dosimeterIconShakeSpeed", 0.9, 0.1, 10.0);
        MASTER_SOUND_VOLUME = clientBuilder
                .comment("Master volume multiplier applied to all Hazardous client sounds. Set to 0 to disable them all")
                .defineInRange("masterSoundVolume", 1.0, 0.0, 1.0);
        GASMASK_BREATHING_VOLUME = clientBuilder
                .comment("Volume multiplier for the looping gasmask breathing sound. Set to 0 to disable")
                .defineInRange("gasmaskBreathingVolume", 0.5, 0.0, 1.0);
        GASMASK_CHOKING_REMAINING_DURABILITY = clientBuilder
                .comment("Remaining gasmask durability fraction at or below which the choking loop replaces breathing (0.1 = 10%, 0 keeps the old zero-durability behavior)")
                .defineInRange("gasmaskChokingRemainingDurability", 0.1, 0.0, 1.0);
        FILTER_REPLENISH_VOLUME = clientBuilder
                .comment("Volume multiplier for the filter replenish sound. Set to 0 to disable")
                .defineInRange("filterReplenishVolume", 0.7, 0.0, 1.0);
        DOSIMETER_HUD_ANCHOR = clientBuilder
                .comment("HUD anchor: top_left, top_center, top_right, center_left, center_right, bottom_left, bottom_center, bottom_right")
                .define("dosimeterHudAnchor", "top_right");
        DOSIMETER_HUD_SCALE = clientBuilder
                .comment("Scale factor for the dosimeter HUD (1.0 = normal, 2.0 = twice as large, 0.5 = half size)")
                .defineInRange("dosimeterHudScale", 1.0, 0.1, 10.0);
        DOSIMETER_HUD_OFFSET_X = clientBuilder
                .comment("Horizontal HUD offset from anchor in pixels")
                .defineInRange("dosimeterHudOffsetX", 8, -5000, 5000);
        DOSIMETER_HUD_OFFSET_Y = clientBuilder
                .comment("Vertical HUD offset from anchor in pixels")
                .defineInRange("dosimeterHudOffsetY", 84, -5000, 5000);
        RESISTANCE_PILLS_HUD_ENABLED = clientBuilder
                .comment("If true, show an on-screen anti-rad pill status indicator while resistance pill effects are active")
                .define("resistancePillsHudEnabled", true);
        RESISTANCE_PILLS_HUD_ANCHOR = clientBuilder
                .comment("HUD anchor: top_left, top_center, top_right, center_left, center_right, bottom_left, bottom_center, bottom_right")
                .define("resistancePillsHudAnchor", "top_left");
        RESISTANCE_PILLS_HUD_SCALE = clientBuilder
                .comment("Scale factor for the resistance pills HUD indicator")
                .defineInRange("resistancePillsHudScale", 1.0, 0.1, 10.0);
        RESISTANCE_PILLS_HUD_OFFSET_X = clientBuilder
                .comment("Horizontal HUD offset from anchor in pixels")
                .defineInRange("resistancePillsHudOffsetX", 8, -5000, 5000);
        RESISTANCE_PILLS_HUD_OFFSET_Y = clientBuilder
                .comment("Vertical HUD offset from anchor in pixels")
                .defineInRange("resistancePillsHudOffsetY", 8, -5000, 5000);
        CURIOS_HEAD_OVERRIDE_HELMET_RENDER = clientBuilder
                .comment("If true, a visible helmet-like Trinkets item can hide the normal helmet armor render when it has its own renderer")
                .define("curiosHeadOverrideHelmetRender", true);
        HIDE_HAZARD_IMMUNITY_EFFECT = clientBuilder
                .comment("If true, hide the Hazard Immunity effect from the inventory and HUD effect list")
                .define("hideHazardImmunityEffect", false);

        ModConfigEvents.loading(Hazardous.MODID).register(Config::invalidateCaches);
        ModConfigEvents.reloading(Hazardous.MODID).register(Config::onConfigReloading);
        ServerLifecycleEvents.SERVER_STARTING.register(server -> currentServer = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> currentServer = null);

        clientBuilder.pop();
        ConfigRegistry.INSTANCE.register(Hazardous.MODID, ModConfig.Type.CLIENT, clientBuilder.build());
    }

    private static volatile MinecraftServer currentServer;

    private static void onConfigReloading(ModConfig config) {
        invalidateCaches(config);
        if (Hazardous.MODID.equals(config.getModId()) && config.getType() == ModConfig.Type.SERVER) {
            MinecraftServer server = currentServer;
            if (server != null) {
                server.execute(() -> Messages.syncItemEmissionRules(server.getPlayerList().getPlayers(), server.registryAccess()));
            }
        }
    }

    public static boolean isHazardTypeEnabled(Identifier id) {
        return getEnabledHazardTypes().contains(id);
    }

    public static boolean isHazardSourceEnabled(Identifier id) {
        return getEnabledHazardSources().contains(id);
    }

    private static Set<Identifier> getEnabledHazardTypes() {
        Set<Identifier> cached = enabledHazardTypes;
        if (cached == null) {
            Set<Identifier> parsed = new HashSet<>();
            for (String s : ENABLED_HAZARD_TYPES.get()) {
                Identifier rl = Identifier.tryParse(s);
                if (rl == null) {
                    Hazardous.LOGGER.warn("Invalid hazard type id '{}' in config 'enabledHazardTypes'", s);
                    continue;
                }
                parsed.add(rl);
            }
            enabledHazardTypes = parsed;
            return parsed;
        }
        return cached;
    }

    private static Set<Identifier> getEnabledHazardSources() {
        Set<Identifier> cached = enabledHazardSources;
        if (cached == null) {
            Set<Identifier> parsed = new HashSet<>();
            for (String s : ENABLED_HAZARD_SOURCES.get()) {
                Identifier rl = Identifier.tryParse(s);
                if (rl == null) {
                    Hazardous.LOGGER.warn("Invalid hazard source id '{}' in config 'enabledHazardSources'", s);
                    continue;
                }
                parsed.add(rl);
            }
            enabledHazardSources = parsed;
            return parsed;
        }
        return cached;
    }

    private static void invalidateCaches(ModConfig config) {
        if (!Hazardous.MODID.equals(config.getModId())) {
            return;
        }
        enabledHazardTypes = null;
        enabledHazardSources = null;
    }

    public static Optional<Identifier> getGeigerDisplayHazardType() {
        String value = GEIGER_DISPLAY_HAZARD_TYPE.get();
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(Identifier.tryParse(value));
    }

    public static Optional<Identifier> getGasmaskProtectedType() {
        String value = GASMASK_PROTECTED_TYPE.get();
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(Identifier.tryParse(value));
    }

    public static Optional<Identifier> getDosimeterDisplayResource() {
        String value = DOSIMETER_DISPLAY_RESOURCE.get();
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(Identifier.tryParse(value));
    }

    public static Optional<Identifier> getPillsAttribute() {
        String value = PILLS_ATTRIBUTE.get();
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(Identifier.tryParse(value));
    }

    public static Optional<Identifier> getResistancePillsAttribute() {
        String value = RESISTANCE_PILLS_ATTRIBUTE.get();
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(Identifier.tryParse(value));
    }

    public static GeigerHudAnchor getGeigerHudAnchor() {
        return GeigerHudAnchor.fromName(GEIGER_HUD_ANCHOR.get());
    }

    public static GeigerHudAnchor getDosimeterHudAnchor() {
        return GeigerHudAnchor.fromName(DOSIMETER_HUD_ANCHOR.get());
    }

    public static GeigerHudAnchor getResistancePillsHudAnchor() {
        return GeigerHudAnchor.fromName(RESISTANCE_PILLS_HUD_ANCHOR.get());
    }

    public static float getClampedMasterSoundVolume() {
        return clampSoundVolume(MASTER_SOUND_VOLUME.get());
    }

    public static float applyMasterSoundVolume(double baseVolume) {
        return clampSoundVolume(getClampedMasterSoundVolume() * Math.max(0.0, baseVolume));
    }

    public static float applyMasterSoundVolume(ModConfigSpec.DoubleValue soundVolume) {
        return applyMasterSoundVolume(soundVolume.get());
    }

    private static float clampSoundVolume(double value) {
        return (float) Math.max(0.0, Math.min(1.0, value));
    }

    public enum GeigerHudAnchor {
        TOP_LEFT,
        TOP_CENTER,
        TOP_RIGHT,
        CENTER_LEFT,
        CENTER_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_CENTER,
        BOTTOM_RIGHT;

        public static GeigerHudAnchor fromName(String value) {
            if (value == null) {
                return TOP_RIGHT;
            }
            return switch (value.toLowerCase(Locale.ROOT)) {
                case "top_left" -> TOP_LEFT;
                case "top_center" -> TOP_CENTER;
                case "bottom_left" -> BOTTOM_LEFT;
                case "center_left" -> CENTER_LEFT;
                case "center_right" -> CENTER_RIGHT;
                case "bottom_center" -> BOTTOM_CENTER;
                case "bottom_right" -> BOTTOM_RIGHT;
                default -> TOP_RIGHT;
            };
        }
    }
}
