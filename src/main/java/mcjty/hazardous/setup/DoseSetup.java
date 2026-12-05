package mcjty.hazardous.setup;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.data.PlayerHazardData;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

public class DoseSetup {

    public static final AttachmentType<PlayerHazardData> PLAYER_HAZARD_DATA = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Hazardous.MODID, "playerdosedata"),
            builder -> builder.initializer(PlayerHazardData::new)
                    .persistent(CompoundTag.CODEC.xmap(tag -> {
                        PlayerHazardData data = new PlayerHazardData();
                        data.loadNBTData(tag);
                        return data;
                    }, PlayerHazardData::saveNBTData))
                    .copyOnDeath());
    public static void register() {
        // Class initialization registers the attachment.
    }
}
