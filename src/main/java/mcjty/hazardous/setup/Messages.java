package mcjty.hazardous.setup;

import mcjty.hazardous.data.HazardManager;
import mcjty.hazardous.network.PacketClientFx;
import mcjty.hazardous.network.PacketPlayerDose;
import mcjty.hazardous.network.PacketRadiationAtPos;
import mcjty.hazardous.network.PacketResistancePillStatus;
import mcjty.hazardous.network.PacketSyncItemEmissionRules;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.List;

public class Messages {

    public static void registerMessages(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(PacketRadiationAtPos.TYPE, PacketRadiationAtPos.STREAM_CODEC, (payload, context) -> payload.handle());
        registrar.playToClient(PacketPlayerDose.TYPE, PacketPlayerDose.STREAM_CODEC, (payload, context) -> payload.handle());
        registrar.playToClient(PacketResistancePillStatus.TYPE, PacketResistancePillStatus.STREAM_CODEC, (payload, context) -> payload.handle());
        registrar.playToClient(PacketClientFx.TYPE, PacketClientFx.STREAM_CODEC, (payload, context) -> payload.handle());
        registrar.playToClient(PacketSyncItemEmissionRules.TYPE, PacketSyncItemEmissionRules.STREAM_CODEC, (payload, context) -> payload.handle());
    }

    public static void sendToPlayer(CustomPacketPayload packet, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, packet);
        }
    }

    public static void onDatapackSync(OnDatapackSyncEvent event) {
        ServerPlayer joining = event.getPlayer();
        List<ServerPlayer> players = joining == null ? event.getPlayerList().getPlayers() : List.of(joining);
        syncItemEmissionRules(players, event.getPlayerList().getServer().registryAccess());
    }

    public static void syncItemEmissionRules(List<ServerPlayer> players, RegistryAccess registryAccess) {
        if (players.isEmpty()) {
            return;
        }
        var packet = new PacketSyncItemEmissionRules(HazardManager.getItemEmissionRules(registryAccess));
        for (ServerPlayer player : players) {
            sendToPlayer(packet, player);
        }
    }
}
