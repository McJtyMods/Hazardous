package mcjty.hazardous;

import mcjty.hazardous.commands.ModCommands;
import mcjty.hazardous.data.CustomRegistries;
import mcjty.hazardous.setup.Config;
import mcjty.hazardous.setup.Messages;
import mcjty.hazardous.setup.ModSetup;
import mcjty.hazardous.setup.Registration;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class Hazardous implements ModInitializer {

    public static final String MODID = "hazardous";
    public static final Logger LOGGER = LogManager.getLogger(MODID);
    public static final ModSetup setup = new ModSetup();

    @Override
    public void onInitialize() {
        Config.register();
        Registration.register();
        CustomRegistries.init();
        Messages.registerMessages();
        setup.init();

        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> ModCommands.register(dispatcher));
        ServerTickEvents.START_LEVEL_TICK.register(level -> level.players().forEach(EventHandlers::onPlayerTick));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, player, alive) -> {
            if (!alive) {
                EventHandlers.onPlayerRespawn(player);
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                Messages.syncItemEmissionRules(List.of(handler.player), server.registryAccess()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> EventHandlers.onPlayerLoggedOut(handler.player));
        ServerLifecycleEvents.SERVER_STARTED.register(server -> CustomRegistries.validate(server.registryAccess()));
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
            if (success) {
                CustomRegistries.validate(server.registryAccess());
                Messages.syncItemEmissionRules(server.getPlayerList().getPlayers(), server.registryAccess());
            }
        });
    }
}
