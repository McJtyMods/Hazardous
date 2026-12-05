package mcjty.hazardous.client;

import eu.pb4.trinkets.api.client.TrinketRendererRegistry;
import mcjty.hazardous.compat.TrinketsCompat;
import mcjty.hazardous.setup.Registration;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

public class GasmaskTrinketRenderer {

    public static void register() {
        TrinketRendererRegistry.registerRenderer(Registration.GASMASK.get(),
                (stack, slot, parent, poses, collector, light, state, yaw, pitch) -> {
                    if (state instanceof HumanoidRenderState humanoid) {
                        var model = GasmaskRenderHelper.getModel();
                        collector.submitModel(model, humanoid, poses, model.renderType(GasmaskRenderHelper.TEXTURE),
                                light, OverlayTexture.NO_OVERLAY, humanoid.outlineColor, null);
                        if (stack.hasFoil()) {
                            collector.order(1).submitModel(model, humanoid, poses, RenderTypes.armorEntityGlint(),
                                    light, OverlayTexture.NO_OVERLAY, humanoid.outlineColor, null);
                        }
                    }
                });
    }

    public static boolean overridesHelmet(LivingEntity wearer) {
        return TrinketsCompat.findHeadItem(wearer, stack -> {
            var equipment = stack.get(DataComponents.EQUIPPABLE);
            return equipment != null && equipment.slot() == EquipmentSlot.HEAD
                    && TrinketRendererRegistry.hasRenderer(stack.getItem());
        }, true).isPresent();
    }
}
