package mcjty.hazardous.client;

import mcjty.hazardous.items.model.GasmaskModel;
import mcjty.hazardous.setup.Config;
import mcjty.hazardous.setup.Registration;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

public class ClientRegistration {

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(Registration.RADIATION_PURIFIER_CONTROLLER.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(Registration.RADIATION_PURIFIER_BASE.get(), RenderType.cutout());
            if (ModList.get().isLoaded("curios")) {
                CuriosRendererRegistry.register(Registration.GASMASK.get(), GasmaskCurioRenderer::new);
            }
        });
    }

    public static void registerExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new GasmaskItemClient(), Registration.GASMASK.get());
        event.registerMobEffect(new IClientMobEffectExtensions() {

            @Override
            public boolean isVisibleInInventory(MobEffectInstance instance) {
                return !Config.HIDE_HAZARD_IMMUNITY_EFFECT.get();
            }

            @Override
            public boolean isVisibleInGui(MobEffectInstance instance) {
                return !Config.HIDE_HAZARD_IMMUNITY_EFFECT.get();
            }
        }, Registration.HAZARD_IMMUNITY.get());
    }

    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GasmaskModel.LAYER_LOCATION, GasmaskModel::createBodyLayer);
    }
}
