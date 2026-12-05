package mcjty.hazardous.setup;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.data.PlayerHazardData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class DoseSetup {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Hazardous.MODID);
    public static final Supplier<AttachmentType<StoredDose>> PLAYER_HAZARD_DATA = ATTACHMENTS.register("playerdosedata",
            () -> AttachmentType.serializable(StoredDose::new).copyOnDeath().build());

    public static class StoredDose implements INBTSerializable<Tag> {

        private final PlayerHazardData data = new PlayerHazardData();

        public PlayerHazardData data() {
            return data;
        }

        @Override
        public Tag serializeNBT(HolderLookup.Provider registries) {
            return data.saveNBTData();
        }

        @Override
        public void deserializeNBT(HolderLookup.Provider registries, Tag tag) {
            data.loadNBTData(tag);
        }
    }
}
