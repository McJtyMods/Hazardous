package mcjty.hazardous.setup;

import mcjty.hazardous.data.HazardManager;
import mcjty.hazardous.network.PacketClientFx;
import mcjty.hazardous.network.PacketPlayerDose;
import mcjty.hazardous.network.PacketRadiationAtPos;
import mcjty.hazardous.network.PacketResistancePillStatus;
import mcjty.hazardous.network.PacketSyncItemEmissionRules;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public class Messages {

    public static void registerMessages() {
        var registrar = PayloadTypeRegistry.clientboundPlay();
        registrar.register(PacketRadiationAtPos.TYPE, PacketRadiationAtPos.STREAM_CODEC);
        registrar.register(PacketPlayerDose.TYPE, PacketPlayerDose.STREAM_CODEC);
        registrar.register(PacketResistancePillStatus.TYPE, PacketResistancePillStatus.STREAM_CODEC);
        registrar.register(PacketClientFx.TYPE, PacketClientFx.STREAM_CODEC);
        registrar.register(PacketSyncItemEmissionRules.TYPE, PacketSyncItemEmissionRules.STREAM_CODEC);
    }

    public static void sendToPlayer(CustomPacketPayload packet, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            if (ServerPlayNetworking.canSend(serverPlayer, packet.type())) {
                ServerPlayNetworking.send(serverPlayer, packet);
            }
        }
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
