package mcjty.hazardous.network;

import mcjty.hazardous.client.ClientItemEmissionData;
import mcjty.hazardous.data.HazardManager.ItemEmissionRule;
import mcjty.hazardous.data.objects.HazardSource.Association.Item.ItemStackPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public record PacketSyncItemEmissionRules(List<ItemEmissionRule> rules) {

    public static PacketSyncItemEmissionRules create(FriendlyByteBuf buf) {
        return new PacketSyncItemEmissionRules(buf.readList(buffer -> new ItemEmissionRule(
                buffer.readResourceLocation(), buffer.readDouble(), buffer.readList(PacketSyncItemEmissionRules::readPredicate))));
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeCollection(rules, (buffer, rule) -> {
            buffer.writeResourceLocation(rule.hazardTypeId());
            buffer.writeDouble(rule.baseIntensity());
            buffer.writeCollection(rule.stacks(), PacketSyncItemEmissionRules::writePredicate);
        });
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null && connection.getConnection() == context.get().getNetworkManager()) {
            ClientItemEmissionData.updateRules(rules);
        }
    }

    private static ItemStackPredicate readPredicate(FriendlyByteBuf buf) {
        return new ItemStackPredicate(buf.readResourceLocation(), buf.readBoolean(), buf.readVarInt(), Optional.ofNullable(buf.readNbt()));
    }

    private static void writePredicate(FriendlyByteBuf buf, ItemStackPredicate predicate) {
        buf.writeResourceLocation(predicate.itemOrTag());
        buf.writeBoolean(predicate.isTag());
        buf.writeVarInt(predicate.count());
        buf.writeNbt(predicate.nbt().orElse(null));
    }
}
