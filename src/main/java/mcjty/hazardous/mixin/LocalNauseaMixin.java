package mcjty.hazardous.mixin;

import mcjty.hazardous.client.ClientFxManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class LocalNauseaMixin {

    @Inject(method = "getEffectBlendFactor", at = @At("RETURN"), cancellable = true)
    private void hazardous$blendNausea(Holder<MobEffect> effect, float partialTick, CallbackInfoReturnable<Float> callback) {
        if (effect == MobEffects.NAUSEA && (Object) this == Minecraft.getInstance().player) {
            callback.setReturnValue(Math.max(callback.getReturnValueF(), ClientFxManager.getNauseaIntensity()));
        }
    }
}
