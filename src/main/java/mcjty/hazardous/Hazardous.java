package mcjty.hazardous;

import mcjty.hazardous.client.ClientFxManager;
import mcjty.hazardous.client.ClientItemEmissionData;
import mcjty.hazardous.client.ClientRegistration;
import mcjty.hazardous.client.ItemEmissionTooltipHandler;
import mcjty.hazardous.client.RadiationOverlayRenderer;
import mcjty.hazardous.client.SoundController;
import mcjty.hazardous.client.gui.GuiRadiationPurifier;
import mcjty.hazardous.data.CustomRegistries;
import mcjty.hazardous.datagen.DataGenerators;
import mcjty.hazardous.setup.Config;
import mcjty.hazardous.setup.Messages;
import mcjty.hazardous.setup.ModSetup;
import mcjty.hazardous.setup.Registration;
import mcjty.lib.datagen.DataGen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(Hazardous.MODID)
public class Hazardous {
    public static final String MODID = "hazardous";
    public static final Logger LOGGER = LogManager.getLogger(MODID);

    public static final ModSetup setup = new ModSetup();

    public Hazardous(IEventBus bus, ModContainer container) {
        Dist dist = FMLEnvironment.dist;

        Config.register(container);
        bus.addListener(Messages::registerMessages);
        bus.addListener(Registration::registerCapabilities);
        bus.addListener(Config::onConfigLoading);
        bus.addListener(Config::onConfigReloading);
        Registration.register(bus);
        bus.addListener(setup::init);
        bus.addListener(this::onDataGen);
        IEventBus forgeBus = NeoForge.EVENT_BUS;
        forgeBus.addListener(CustomRegistries::onDatapackSync);
        forgeBus.addListener(Messages::onDatapackSync);
        forgeBus.addListener(EventHandlers::onPlayerRespawn);
        forgeBus.addListener(EventHandlers::onPlayerLoggedOut);
        forgeBus.addListener(EventHandlers::onPlayerTickEvent);
        forgeBus.addListener(EventHandlers::commandRegister);

        if (dist.isClient()) {
            bus.addListener(ClientRegistration::onClientSetup);
            bus.addListener(ClientRegistration::registerExtensions);
            bus.addListener(ClientRegistration::registerLayerDefinitions);
            bus.addListener(GuiRadiationPurifier::registerScreen);
            forgeBus.addListener(ClientFxManager::onClientTick);
            forgeBus.addListener(ClientFxManager::onCameraAngles);
            forgeBus.addListener(ClientFxManager::onRenderOverlay);
            forgeBus.addListener(RadiationOverlayRenderer::onRender);
            forgeBus.addListener(SoundController::onClientTick);
            forgeBus.addListener(SoundController::onPlaySound);
            forgeBus.addListener(SoundController::onRightClickItem);
            forgeBus.addListener(ItemEmissionTooltipHandler::onItemTooltip);
            forgeBus.addListener(ClientItemEmissionData::onLogout);
        }
    }

    private void onDataGen(GatherDataEvent event) {
        DataGen datagen = new DataGen(MODID, event);
        DataGenerators.datagen(datagen);
        datagen.generate();
    }
}
