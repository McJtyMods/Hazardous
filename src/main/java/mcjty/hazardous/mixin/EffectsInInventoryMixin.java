package mcjty.hazardous.mixin;

import mcjty.hazardous.setup.Config;
import mcjty.hazardous.setup.Registration;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;

@Mixin(EffectsInInventory.class)
abstract class EffectsInInventoryMixin {

    @Redirect(method = "extractRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;getActiveEffects()Ljava/util/Collection;"))
    private Collection<MobEffectInstance> hazardous$visibleEffects(LocalPlayer player) {
        var effects = player.getActiveEffects();
        if (!Config.HIDE_HAZARD_IMMUNITY_EFFECT.get()) {
            return effects;
        }
        return effects.stream().filter(effect -> !effect.is(Registration.hazardImmunity())).toList();
    }
}
