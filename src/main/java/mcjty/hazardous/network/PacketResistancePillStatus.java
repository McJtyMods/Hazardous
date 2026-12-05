package mcjty.hazardous.network;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.client.ClientData;
import mcjty.hazardous.data.PlayerHazardData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public record PacketResistancePillStatus(Map<ResourceLocation, PlayerHazardData.ResistancePillStatus> values) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "resistancepillstatus");

    public static final Type<PacketResistancePillStatus> TYPE = new Type<>(ID);
    public static final StreamCodec<FriendlyByteBuf, PacketResistancePillStatus> STREAM_CODEC =
            StreamCodec.ofMember(PacketResistancePillStatus::write, PacketResistancePillStatus::create);

    @Override
    public Type<PacketResistancePillStatus> type() {
        return TYPE;
    }

    public static PacketResistancePillStatus create(FriendlyByteBuf buf) {
        Map<ResourceLocation, PlayerHazardData.ResistancePillStatus> values = new HashMap<>();
        int size = buf.readInt();
        for (int i = 0; i < size; i++) {
            values.put(buf.readResourceLocation(), new PlayerHazardData.ResistancePillStatus(buf.readDouble(), buf.readInt(), buf.readLong()));
        }
        return new PacketResistancePillStatus(values);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(values.size());
        for (Map.Entry<ResourceLocation, PlayerHazardData.ResistancePillStatus> entry : values.entrySet()) {
            buf.writeResourceLocation(entry.getKey());
            buf.writeDouble(entry.getValue().amount());
            buf.writeInt(entry.getValue().stacks());
            buf.writeLong(entry.getValue().expiresAt());
        }
    }

    public void handle() {
        ClientData.setResistancePillStatuses(values);
    }
}
