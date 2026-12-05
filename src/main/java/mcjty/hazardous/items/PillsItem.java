package mcjty.hazardous.items;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.data.CustomRegistries;
import mcjty.hazardous.data.PlayerHazardData;
import mcjty.hazardous.data.PlayerHazardDataDispatcher;
import mcjty.hazardous.data.objects.HazardType;
import mcjty.hazardous.setup.Config;
import mcjty.hazardous.setup.HazardAttributes;
import mcjty.hazardous.setup.Registration;
import mcjty.lib.builder.TooltipBuilder;
import mcjty.lib.items.BaseItem;
import mcjty.lib.varia.Tools;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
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
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

public class PillsItem extends BaseItem {

    private static final TooltipBuilder TOOLTIP = new TooltipBuilder()
            .info(
                    TooltipBuilder.header(),
                    TooltipBuilder.general("desc"),
                    TooltipBuilder.parameter("attribute", stack -> TooltipNameHelper.getAttributeName(Config.getPillsAttribute().orElse(null))),
                    TooltipBuilder.parameter("heal", stack -> String.format(Locale.ROOT, "%.2f", Mth.clamp(Config.PILLS_DOSE_HEAL.get(), 0.0, 1_000_000.0))),
                    TooltipBuilder.general("usage")
            );

    public PillsItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }

        Optional<Identifier> attributeId = Config.getPillsAttribute();
        double healAmount = Mth.clamp(Config.PILLS_DOSE_HEAL.get(), 0.0, 1_000_000.0);
        if (attributeId.isEmpty() || healAmount <= 0.0) {
            return InteractionResult.PASS;
        }

        Registry<HazardType> hazardTypes = Tools.getRegistryAccess(level).lookupOrThrow(CustomRegistries.HAZARD_TYPE_REGISTRY_KEY);
        double curedDose = PlayerHazardDataDispatcher.getPlayerHazardData(player)
                .map(data -> removeDoseForAttribute(data, hazardTypes, attributeId.get(), healAmount))
                .orElse(0.0);
        if (curedDose <= 0.0) {
            return InteractionResult.PASS;
        }

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), Registration.PILLS_USE.get(), SoundSource.PLAYERS, 0.6f, 1.1f);
        serverPlayer.sendSystemMessage(
                Component.translatable(
                        "message." + Hazardous.MODID + ".pills.cured",
                        String.format(Locale.ROOT, "%.2f", curedDose)
                ),
                false
        );
        return InteractionResult.SUCCESS_SERVER;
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

    private static double removeDoseForAttribute(PlayerHazardData data, Registry<HazardType> hazardTypes, Identifier attributeId, double healAmount) {
        double removed = 0.0;
        for (HazardType hazardType : hazardTypes) {
            Identifier hazardTypeId = hazardTypes.getKey(hazardType);
            if (hazardTypeId == null) {
                continue;
            }
            Identifier resistanceAttributeId = HazardAttributes.resolveResistanceAttributeId(hazardTypeId, hazardType);
            if (attributeId.equals(resistanceAttributeId)) {
                removed += data.removeDose(hazardTypeId, healAmount);
            }
        }
        return removed;
    }
}
