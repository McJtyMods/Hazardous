package mcjty.hazardous.mixin;

import mcjty.hazardous.client.GasmaskTrinketRenderer;
import mcjty.hazardous.setup.Config;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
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
        if (wearer instanceof Player && Config.CURIOS_HEAD_OVERRIDE_HELMET_RENDER.get()
                && FabricLoader.getInstance().isModLoaded("trinkets_updated") && GasmaskTrinketRenderer.overridesHelmet(wearer)) {
            state.headEquipment = ItemStack.EMPTY;
        }
    }
}
