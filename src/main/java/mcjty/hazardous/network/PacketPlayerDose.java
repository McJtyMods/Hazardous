package mcjty.hazardous.network;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.client.ClientData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public record PacketPlayerDose(Map<Identifier, Double> values) implements CustomPacketPayload {

    public static final Identifier ID = Identifier.fromNamespaceAndPath(Hazardous.MODID, "playerdose");

    public static final Type<PacketPlayerDose> TYPE = new Type<>(ID);
    public static final StreamCodec<FriendlyByteBuf, PacketPlayerDose> STREAM_CODEC =
            StreamCodec.ofMember(PacketPlayerDose::write, PacketPlayerDose::create);

    @Override
    public Type<PacketPlayerDose> type() {
        return TYPE;
    }

    public static PacketPlayerDose create(FriendlyByteBuf buf) {
        Map<Identifier, Double> values = new HashMap<>();
        int size = buf.readInt();
        for (int i = 0; i < size; i++) {
            values.put(buf.readIdentifier(), buf.readDouble());
        }
        return new PacketPlayerDose(values);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(values.size());
        for (Map.Entry<Identifier, Double> entry : values.entrySet()) {
            buf.writeIdentifier(entry.getKey());
            buf.writeDouble(entry.getValue());
        }
    }

    public void handle() {
        ClientData.setDoseValues(values);
    }
}
