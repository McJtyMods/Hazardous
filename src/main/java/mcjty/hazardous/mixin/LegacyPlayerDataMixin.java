package mcjty.hazardous.mixin;

import mcjty.hazardous.setup.DoseSetup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class LegacyPlayerDataMixin {

    @Inject(method = "load", at = @At("RETURN"))
    private void hazardous$loadForgeDose(CompoundTag data, CallbackInfo callback) {
        if ((Object) this instanceof Player player && !player.hasData(DoseSetup.PLAYER_HAZARD_DATA)) {
            var legacy = data.getCompound("ForgeCaps").get("hazardous:playerdosedata");
            if (legacy != null) {
                player.getData(DoseSetup.PLAYER_HAZARD_DATA).data().loadNBTData(legacy);
            }
        }
    }
}
