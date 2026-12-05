package mcjty.hazardous.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import mcjty.hazardous.client.GasmaskRenderHelper;
import mcjty.hazardous.setup.Registration;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HumanoidArmorLayer.class)
abstract class GasmaskArmorModelMixin {

    @WrapOperation(method = "renderArmorPiece", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;getArmorModel(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/client/model/HumanoidModel;"))
    private HumanoidModel<?> hazardous$gasmaskModel(HumanoidArmorLayer<?, ?, ?> layer, HumanoidRenderState state, EquipmentSlot slot,
                                                   Operation<HumanoidModel<?>> original, PoseStack poses,
                                                   SubmitNodeCollector collector, ItemStack stack) {
        if (stack.is(Registration.GASMASK.get())) {
            return GasmaskRenderHelper.getModel();
        }
        return original.call(layer, state, slot);
    }
}
