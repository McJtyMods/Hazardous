package mcjty.hazardous.network;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.client.ClientItemEmissionData;
import mcjty.hazardous.data.HazardManager.ItemEmissionRule;
import mcjty.hazardous.data.objects.HazardSource.Association.Item.ItemStackPredicate;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Optional;

public record PacketSyncItemEmissionRules(List<ItemEmissionRule> rules) implements CustomPacketPayload {

    public static final Identifier ID = Identifier.fromNamespaceAndPath(Hazardous.MODID, "item_emission_rules");

    public static final Type<PacketSyncItemEmissionRules> TYPE = new Type<>(ID);
    private static final StreamCodec<FriendlyByteBuf, ItemStackPredicate> PREDICATE_CODEC =
            StreamCodec.of(PacketSyncItemEmissionRules::writePredicate, PacketSyncItemEmissionRules::readPredicate);
    private static final StreamCodec<FriendlyByteBuf, ItemEmissionRule> RULE_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, ItemEmissionRule::hazardTypeId,
            ByteBufCodecs.DOUBLE, ItemEmissionRule::baseIntensity,
            PREDICATE_CODEC.apply(ByteBufCodecs.list()), ItemEmissionRule::stacks,
            ItemEmissionRule::new);
    public static final StreamCodec<FriendlyByteBuf, PacketSyncItemEmissionRules> STREAM_CODEC =
            RULE_CODEC.apply(ByteBufCodecs.list()).map(PacketSyncItemEmissionRules::new, PacketSyncItemEmissionRules::rules);

    @Override
    public Type<PacketSyncItemEmissionRules> type() {
        return TYPE;
    }

    public void handle() {
        ClientItemEmissionData.updateRules(rules);
    }

    private static ItemStackPredicate readPredicate(FriendlyByteBuf buf) {
        return new ItemStackPredicate(buf.readIdentifier(), buf.readBoolean(), buf.readVarInt(), Optional.ofNullable(buf.readNbt()));
    }

    private static void writePredicate(FriendlyByteBuf buf, ItemStackPredicate predicate) {
        buf.writeIdentifier(predicate.itemOrTag());
        buf.writeBoolean(predicate.isTag());
        buf.writeVarInt(predicate.count());
        buf.writeNbt(predicate.nbt().orElse(null));
    }
}
