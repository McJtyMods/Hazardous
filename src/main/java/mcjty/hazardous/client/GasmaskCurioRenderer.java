package mcjty.hazardous.client;

import com.mojang.blaze3d.vertex.PoseStack;
import mcjty.hazardous.items.model.GasmaskModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class GasmaskCurioRenderer implements ICurioRenderer {

    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack, SlotContext slotContext, PoseStack poseStack, SubmitNodeCollector collector, int light,
            S state, RenderLayerParent<S, M> parent, EntityRendererProvider.Context context, float yaw, float pitch) {
        if (state instanceof HumanoidRenderState humanoid) {
            GasmaskModel model = GasmaskRenderHelper.getModel();
            collector.submitModel(model, humanoid, poseStack, model.renderType(GasmaskRenderHelper.TEXTURE),
                    light, OverlayTexture.NO_OVERLAY, humanoid.outlineColor, null);
            if (stack.hasFoil()) {
                collector.order(1).submitModel(model, humanoid, poseStack, RenderTypes.armorEntityGlint(),
                        light, OverlayTexture.NO_OVERLAY, humanoid.outlineColor, null);
            }
        }
    }
}
