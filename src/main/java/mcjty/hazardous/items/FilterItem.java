package mcjty.hazardous.items;

import mcjty.hazardous.setup.Config;
import mcjty.lib.builder.TooltipBuilder;
import mcjty.lib.items.BaseItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class FilterItem extends BaseItem {

    private static final TooltipBuilder TOOLTIP = new TooltipBuilder()
            .info(
                    TooltipBuilder.header(),
                    TooltipBuilder.general("desc"),
                    TooltipBuilder.parameter("restore", stack -> Integer.toString(Config.GASMASK_FILTER_RESTORE.get())),
                    TooltipBuilder.general("rightclick"),
                    TooltipBuilder.general("crafting")
            );

    public FilterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack filterStack = player.getItemInHand(hand);
        ItemStack gasmask = GasmaskItem.findEquippedGasmask(player, stack -> stack.getDamageValue() > 0).orElse(ItemStack.EMPTY);
        if (gasmask.isEmpty()) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            int restore = Mth.clamp(Config.GASMASK_FILTER_RESTORE.get(), 1, Integer.MAX_VALUE);
            int repaired = GasmaskItem.restoreDurability(gasmask, restore);
            if (repaired <= 0) {
                return InteractionResult.PASS;
            }
            if (!player.getAbilities().instabuild) {
                filterStack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        Identifier id = BuiltInRegistries.ITEM.getKey(this);
        if (id != null && TOOLTIP.isActive()) {
            List<Component> lines = new ArrayList<>();
            TOOLTIP.makeTooltip(id, stack, lines, flag);
            lines.forEach(tooltip);
        }
    }
}
