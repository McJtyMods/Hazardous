package mcjty.hazardous.mixin;

import mcjty.hazardous.setup.DoseSetup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class LegacyPlayerDataMixin {

    @Inject(method = "load", at = @At("RETURN"))
    private void hazardous$loadForgeDose(ValueInput data, CallbackInfo callback) {
        if ((Object) this instanceof Player player && !player.hasAttached(DoseSetup.PLAYER_HAZARD_DATA)) {
            var legacy = data.childOrEmpty("neoforge:attachments").read("hazardous:playerdosedata", CompoundTag.CODEC)
                    .map(tag -> tag.getCompound("dose").orElse(tag))
                    .or(() -> data.childOrEmpty("ForgeCaps").read("hazardous:playerdosedata", CompoundTag.CODEC))
                    .orElse(null);
            if (legacy != null) {
                player.getAttachedOrCreate(DoseSetup.PLAYER_HAZARD_DATA).loadNBTData(legacy);
            }
        }
    }
}
