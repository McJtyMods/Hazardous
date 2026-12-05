package mcjty.hazardous.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import mcjty.hazardous.client.CuriosHelmetRenderOverride;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
abstract class HumanoidArmorLayerMixin {

    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;"
            + "Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;I"
            + "Lnet/minecraft/client/model/HumanoidModel;FFFFFF)V", at = @At("HEAD"), cancellable = true)
    private void hazardous$hideHelmet(PoseStack poseStack, MultiBufferSource buffers, LivingEntity wearer,
                                      EquipmentSlot slot, int light, HumanoidModel<?> model, float limbSwing,
                                      float limbSwingAmount, float partialTick, float age, float yaw, float pitch,
                                      CallbackInfo callback) {
        if (wearer instanceof Player && CuriosHelmetRenderOverride.shouldHideDefaultHelmet(wearer, slot)) {
            callback.cancel();
        }
    }
}
