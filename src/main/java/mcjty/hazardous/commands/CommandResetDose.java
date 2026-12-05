package mcjty.hazardous.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import mcjty.hazardous.data.PlayerHazardDataDispatcher;
import mcjty.hazardous.setup.TimedAttributeEffects;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class CommandResetDose {

    public static ArgumentBuilder<CommandSourceStack, ?> register(CommandDispatcher<CommandSourceStack> dispatcher) {
        return Commands.literal("resetdose")
                .requires(Commands.hasPermission(Commands.LEVEL_MODERATORS))
                .executes(CommandResetDose::runSelf)
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(CommandResetDose::runOther));
    }

    private static int runSelf(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        resetDose(context.getSource(), player);
        return 0;
    }

    private static int runOther(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        resetDose(context.getSource(), player);
        return 0;
    }

    private static void resetDose(CommandSourceStack source, ServerPlayer player) {
        PlayerHazardDataDispatcher.getPlayerHazardData(player).ifPresent(store -> {
            TimedAttributeEffects.clearAllModifiers(player, store);
            store.clear();
        });
        if (source.getEntity() == player) {
            source.sendSuccess(() -> Component.translatable("command.hazardous.resetdose.global"), false);
        } else {
            source.sendSuccess(() -> Component.translatable("command.hazardous.resetdose.player", player.getGameProfile().name()), false);
        }
    }
}
