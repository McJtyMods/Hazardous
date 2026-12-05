package mcjty.hazardous.setup;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.data.HazardManager;
import mcjty.hazardous.network.PacketClientFx;
import mcjty.hazardous.network.PacketPlayerDose;
import mcjty.hazardous.network.PacketRadiationAtPos;
import mcjty.hazardous.network.PacketResistancePillStatus;
import mcjty.hazardous.network.PacketSyncItemEmissionRules;
import mcjty.lib.network.CustomPacketPayload;
import mcjty.lib.network.PlayPayloadContext;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class Messages {

    private static final String PROTOCOL_VERSION = "1.1";
    private static SimpleChannel channel;

    public static void registerMessages() {
        channel = NetworkRegistry.newSimpleChannel(new ResourceLocation(Hazardous.MODID, Hazardous.MODID),
                () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);

        registerClientPacket(0, PacketRadiationAtPos.class, PacketRadiationAtPos::create, PacketRadiationAtPos::handle);
        registerClientPacket(1, PacketPlayerDose.class, PacketPlayerDose::create, PacketPlayerDose::handle);
        registerClientPacket(2, PacketResistancePillStatus.class, PacketResistancePillStatus::create, PacketResistancePillStatus::handle);
        registerClientPacket(3, PacketClientFx.class, PacketClientFx::create, PacketClientFx::handle);
        channel.messageBuilder(PacketSyncItemEmissionRules.class, 4, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketSyncItemEmissionRules::write)
                .decoder(PacketSyncItemEmissionRules::create)
                .consumerMainThread(PacketSyncItemEmissionRules::handle)
                .add();
    }

    private static <T extends CustomPacketPayload> void registerClientPacket(int id, Class<T> packetType,
                                                                              Function<FriendlyByteBuf, T> decoder,
                                                                              BiConsumer<T, PlayPayloadContext> handler) {
        channel.messageBuilder(packetType, id, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(CustomPacketPayload::write)
                .decoder(decoder)
                .consumerNetworkThread(PlayPayloadContext.wrap(handler))
                .add();
    }

    public static <T> void sendToPlayer(T packet, Player player) {
        channel.sendTo(packet, ((ServerPlayer) player).connection.connection, NetworkDirection.PLAY_TO_CLIENT);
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

    public static <T> void sendToAllPlayers(ResourceKey<Level> level, T packet) {
        channel.send(PacketDistributor.DIMENSION.with(() -> level), packet);
    }
}
