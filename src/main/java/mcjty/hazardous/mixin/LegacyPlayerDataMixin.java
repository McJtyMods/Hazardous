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

import java.util.Optional;

@Mixin(Entity.class)
abstract class LegacyPlayerDataMixin {

    @Inject(method = "load", at = @At("RETURN"))
    private void hazardous$loadForgeDose(ValueInput data, CallbackInfo callback) {
        if (!((Object) this instanceof Player player)) {
            return;
        }
        var previousAttachment = data.childOrEmpty("neoforge:attachments").read("hazardous:playerdosedata", CompoundTag.CODEC);
        var legacy = previousAttachment.filter(tag -> !tag.contains("dose")).or(() -> {
            if (player.hasData(DoseSetup.PLAYER_HAZARD_DATA)) {
                return Optional.empty();
            }
            return data.childOrEmpty("ForgeCaps").read("hazardous:playerdosedata", CompoundTag.CODEC);
        });
        legacy.ifPresent(tag -> player.getData(DoseSetup.PLAYER_HAZARD_DATA).data().loadNBTData(tag));
    }
}
