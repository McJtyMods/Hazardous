package mcjty.hazardous.mixin;

import mcjty.hazardous.client.CuriosHelmetRenderOverride;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidMobRenderer.class)
abstract class HumanoidArmorLayerMixin {

    @Inject(method = "extractHumanoidRenderState", at = @At("TAIL"))
    private static void hazardous$hideHelmet(LivingEntity wearer, HumanoidRenderState state, float partialTick, ItemModelResolver resolver, CallbackInfo callback) {
        if (wearer instanceof Player && CuriosHelmetRenderOverride.shouldHideDefaultHelmet(wearer, EquipmentSlot.HEAD)) {
            state.headEquipment = ItemStack.EMPTY;
        }
    }
}
