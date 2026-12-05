package mcjty.hazardous.setup;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.data.PlayerHazardData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class DoseSetup {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Hazardous.MODID);
    public static final Supplier<AttachmentType<StoredDose>> PLAYER_HAZARD_DATA = ATTACHMENTS.register("playerdosedata",
            () -> AttachmentType.serializable(StoredDose::new).copyOnDeath().build());

    public static class StoredDose implements ValueIOSerializable {

        private final PlayerHazardData data = new PlayerHazardData();

        public PlayerHazardData data() {
            return data;
        }

        @Override
        public void serialize(ValueOutput output) {
            output.store("dose", CompoundTag.CODEC, data.saveNBTData());
        }

        @Override
        public void deserialize(ValueInput input) {
            data.loadNBTData(input.read("dose", CompoundTag.CODEC).orElse(null));
        }
    }
}
