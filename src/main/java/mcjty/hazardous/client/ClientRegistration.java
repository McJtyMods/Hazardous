package mcjty.hazardous.client;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.client.gui.GuiRadiationPurifier;
import mcjty.hazardous.items.model.GasmaskModel;
import mcjty.hazardous.network.PacketClientFx;
import mcjty.hazardous.network.PacketPlayerDose;
import mcjty.hazardous.network.PacketRadiationAtPos;
import mcjty.hazardous.network.PacketResistancePillStatus;
import mcjty.hazardous.network.PacketSyncItemEmissionRules;
import mcjty.hazardous.setup.Registration;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;

public class ClientRegistration implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(GasmaskModel.LAYER_LOCATION, GasmaskModel::createBodyLayer);
        GuiRadiationPurifier.registerScreen();
        HudElementRegistry.addLast(id("client_fx"), ClientFxManager::onRenderOverlay);
        HudElementRegistry.addLast(id("radiation"), RadiationOverlayRenderer::onRender);
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            ClientFxManager.onClientTick();
            SoundController.onClientTick();
        });
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> ItemEmissionTooltipHandler.append(stack, lines));
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (player instanceof LocalPlayer localPlayer && player.getItemInHand(hand).is(Registration.FILTER.get())) {
                SoundController.startFilterRepair(localPlayer);
            }
            return InteractionResult.PASS;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) -> ClientItemEmissionData.onLogout());
        ClientPlayNetworking.registerGlobalReceiver(PacketRadiationAtPos.TYPE, (packet, context) -> packet.handle());
        ClientPlayNetworking.registerGlobalReceiver(PacketPlayerDose.TYPE, (packet, context) -> packet.handle());
        ClientPlayNetworking.registerGlobalReceiver(PacketResistancePillStatus.TYPE, (packet, context) -> packet.handle());
        ClientPlayNetworking.registerGlobalReceiver(PacketClientFx.TYPE, (packet, context) -> packet.handle());
        ClientPlayNetworking.registerGlobalReceiver(PacketSyncItemEmissionRules.TYPE, (packet, context) -> packet.handle());
        if (FabricLoader.getInstance().isModLoaded("trinkets_updated")) {
            GasmaskTrinketRenderer.register();
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Hazardous.MODID, path);
    }
}
