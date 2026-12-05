package mcjty.hazardous.network;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.client.ClientFxManager;
import mcjty.hazardous.data.objects.ClientFxId;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record PacketClientFx(ClientFxId fxId, double intensity, int durationTicks) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "clientfx");

    public static final Type<PacketClientFx> TYPE = new Type<>(ID);
    public static final StreamCodec<FriendlyByteBuf, PacketClientFx> STREAM_CODEC =
            StreamCodec.ofMember(PacketClientFx::write, PacketClientFx::create);

    @Override
    public Type<PacketClientFx> type() {
        return TYPE;
    }

    public static PacketClientFx create(FriendlyByteBuf buf) {
        return new PacketClientFx(buf.readEnum(ClientFxId.class), buf.readDouble(), buf.readInt());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeEnum(fxId);
        buf.writeDouble(intensity);
        buf.writeInt(durationTicks);
    }

    public void handle() {
        ClientFxManager.activate(fxId, intensity, durationTicks);
    }
}
