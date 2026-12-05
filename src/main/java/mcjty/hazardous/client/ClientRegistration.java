package mcjty.hazardous.client;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.items.model.GasmaskModel;
import mcjty.hazardous.setup.Config;
import mcjty.hazardous.setup.Registration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class ClientRegistration {

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            if (ModList.get().isLoaded("curios")) {
                ICurioRenderer.register(Registration.GASMASK.get(), GasmaskCurioRenderer::new);
            }
        });
    }

    public static void registerHud(RegisterGuiLayersEvent event) {
        event.registerAboveAll(Identifier.fromNamespaceAndPath(Hazardous.MODID, "client_fx"), ClientFxManager::onRenderOverlay);
        event.registerAboveAll(Identifier.fromNamespaceAndPath(Hazardous.MODID, "radiation"), RadiationOverlayRenderer::onRender);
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
