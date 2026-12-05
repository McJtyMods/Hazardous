package mcjty.hazardous.network;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.client.ClientItemEmissionData;
import mcjty.hazardous.data.HazardManager.ItemEmissionRule;
import mcjty.hazardous.data.objects.HazardSource.Association.Item.ItemStackPredicate;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Optional;

public record PacketSyncItemEmissionRules(List<ItemEmissionRule> rules) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "item_emission_rules");

    public static final Type<PacketSyncItemEmissionRules> TYPE = new Type<>(ID);
    public static final StreamCodec<FriendlyByteBuf, PacketSyncItemEmissionRules> STREAM_CODEC =
            StreamCodec.ofMember(PacketSyncItemEmissionRules::write, PacketSyncItemEmissionRules::create);

    @Override
    public Type<PacketSyncItemEmissionRules> type() {
        return TYPE;
    }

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

    public void handle() {
        ClientItemEmissionData.updateRules(rules);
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
