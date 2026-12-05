package mcjty.hazardous.network;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.client.ClientData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public record PacketRadiationAtPos(Map<Identifier, Double> values) implements CustomPacketPayload {

    public static final Identifier ID = Identifier.fromNamespaceAndPath(Hazardous.MODID, "radiationatpos");

    public static final Type<PacketRadiationAtPos> TYPE = new Type<>(ID);
    public static final StreamCodec<FriendlyByteBuf, PacketRadiationAtPos> STREAM_CODEC =
            StreamCodec.ofMember(PacketRadiationAtPos::write, PacketRadiationAtPos::create);

    @Override
    public Type<PacketRadiationAtPos> type() {
        return TYPE;
    }

    public static PacketRadiationAtPos create(FriendlyByteBuf buf) {
        Map<Identifier, Double> values = new HashMap<>();
        int size = buf.readInt();
        for (int i = 0; i < size; i++) {
            values.put(buf.readIdentifier(), buf.readDouble());
        }
        return new  PacketRadiationAtPos(values);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(values.size());
        for (Map.Entry<Identifier, Double> entry : values.entrySet()) {
            buf.writeIdentifier(entry.getKey());
            buf.writeDouble(entry.getValue());
        }
    }

    public void handle() {
        ClientData.setRadiationValues(values);
    }
}
