package mcjty.hazardous.items;

import mcjty.hazardous.compat.CuriosCompat;
import mcjty.hazardous.setup.Config;
import mcjty.hazardous.setup.HazardousTags;
import mcjty.hazardous.setup.Registration;
import mcjty.lib.builder.TooltipBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class GasmaskItem extends Item {

    private static final String LOW_DURABILITY_WARNING_TAG = "hazardous:low_durability_warning_shown";

    private static final TooltipBuilder TOOLTIP = new TooltipBuilder()
            .info(
                    TooltipBuilder.header(),
                    TooltipBuilder.general("desc"),
                    TooltipBuilder.parameter("source", stack -> TooltipNameHelper.getHazardTypeName(Config.getGasmaskProtectedType().orElse(null))),
                    TooltipBuilder.parameter("protection", stack -> String.format(Locale.ROOT, "%.0f%%", Mth.clamp(Config.GASMASK_PROTECTION_LEVEL.get(), 0.0, 1.0) * 100.0)),
                    TooltipBuilder.general("durability")
            );

    public GasmaskItem(Properties properties) {
        super(properties.humanoidArmor(GasmaskArmorMaterial.MATERIAL, ArmorType.HELMET).durability(GasmaskArmorMaterial.DURABILITY));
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

    public static double applyProtectionAndDamage(Player player, Identifier hazardType, double input) {
        if (input <= 0) {
            return input;
        }

        Optional<Identifier> protectedSource = Config.getGasmaskProtectedType();
        if (protectedSource.isEmpty() || !protectedSource.get().equals(hazardType)) {
            return input;
        }

        double protectionLevel = Mth.clamp(Config.GASMASK_PROTECTION_LEVEL.get(), 0.0, 1.0);
        if (protectionLevel <= 0) {
            return input;
        }

        Optional<ItemStack> gasmask = findEquippedGasmask(player, stack -> getRemainingDurability(stack) > 0);
        if (gasmask.isPresent()) {
            damageByOne(gasmask.get(), player);
            return input * (1.0 - protectionLevel);
        }

        Optional<TaggedArmorProtection> taggedArmor = findTaggedProtectiveArmor(player);
        if (taggedArmor.isEmpty()) {
            return input;
        }

        damageArmorByOne(player, taggedArmor.get().slot(), taggedArmor.get().stack());
        return input * (1.0 - protectionLevel);
    }

    public static Optional<ItemStack> findEquippedGasmask(Player player) {
        return findEquippedGasmask(player, stack -> true);
    }

    public static Optional<ItemStack> findEquippedGasmask(Player player, Predicate<ItemStack> predicate) {
        if (ModList.get().isLoaded("curios")) {
            Optional<ItemStack> curioGasmask = CuriosCompat.findFirstHeadOrFaceCurio(player, Registration.GASMASK.get())
                    .filter(predicate);
            if (curioGasmask.isPresent()) {
                return curioGasmask;
            }
        }
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (helmet.is(Registration.GASMASK.get()) && predicate.test(helmet)) {
            return Optional.of(helmet);
        }
        return Optional.empty();
    }

    public static int restoreDurability(ItemStack stack, int amount) {
        if (!(stack.getItem() instanceof GasmaskItem) || amount <= 0 || !stack.isDamageableItem()) {
            return 0;
        }
        int currentDamage = stack.getDamageValue();
        if (currentDamage <= 0) {
            return 0;
        }
        int newDamage = Math.max(0, currentDamage - amount);
        stack.setDamageValue(newDamage);
        if (!isBelowLowDurabilityThreshold(stack)) {
            clearLowDurabilityWarning(stack);
        }
        return currentDamage - newDamage;
    }

    public static int getRemainingDurability(ItemStack stack) {
        if (!stack.isDamageableItem()) {
            return 0;
        }
        return Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
    }

    private static Optional<TaggedArmorProtection> findTaggedProtectiveArmor(Player player) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.isDamageableItem() || !stack.is(HazardousTags.PROTECTIVE_ARMOR)) {
                continue;
            }
            if (stack.is(Registration.GASMASK.get()) || getRemainingDurability(stack) <= 0) {
                continue;
            }
            if (stack.get(DataComponents.EQUIPPABLE) == null || stack.get(DataComponents.EQUIPPABLE).slot() != slot) {
                continue;
            }
            return Optional.of(new TaggedArmorProtection(stack, slot));
        }
        return Optional.empty();
    }

    private static void damageByOne(ItemStack stack, Player player) {
        if (!stack.isDamageableItem()) {
            return;
        }
        updateLowDurabilityWarning(player, stack);
        int maxDamage = stack.getMaxDamage();
        int damage = stack.getDamageValue();
        if (damage >= maxDamage) {
            return;
        }
        if (player instanceof ServerPlayer serverPlayer && !serverPlayer.hasInfiniteMaterials()) {
            int wear = EnchantmentHelper.processDurabilityChange(serverPlayer.level(), stack, 1);
            if (wear > 0) {
                int newDamage = Math.min(maxDamage, damage + wear);
                CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(serverPlayer, stack, newDamage);
                stack.setDamageValue(newDamage);
            }
        }
        updateLowDurabilityWarning(player, stack);
    }

    private static void damageArmorByOne(Player player, EquipmentSlot slot, ItemStack stack) {
        if (!stack.isDamageableItem()) {
            return;
        }
        updateLowDurabilityWarning(player, stack);
        stack.hurtAndBreak(1, player, slot);
        updateLowDurabilityWarning(player, stack);
    }

    private static void updateLowDurabilityWarning(Player player, ItemStack stack) {
        if (!(player instanceof ServerPlayer serverPlayer) || stack.isEmpty() || !stack.isDamageableItem()) {
            return;
        }
        if (!isBelowLowDurabilityThreshold(stack)) {
            clearLowDurabilityWarning(stack);
            return;
        }
        if (!stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(LOW_DURABILITY_WARNING_TAG)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(LOW_DURABILITY_WARNING_TAG, true));
            serverPlayer.sendSystemMessage(Component.translatable("message.hazardous.protection.low_durability", stack.getHoverName())
                    .withStyle(ChatFormatting.YELLOW), false);
        }
    }

    private static void clearLowDurabilityWarning(ItemStack stack) {
        if (stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(LOW_DURABILITY_WARNING_TAG)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(LOW_DURABILITY_WARNING_TAG));
        }
    }

    private static boolean isBelowLowDurabilityThreshold(ItemStack stack) {
        return (long) getRemainingDurability(stack) * 10L < stack.getMaxDamage();
    }

    private record TaggedArmorProtection(ItemStack stack, EquipmentSlot slot) {
    }
}
