package mcjty.hazardous.compat;

import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import mcjty.hazardous.setup.Registration;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class TrinketsCompat {

    public static boolean hasActiveGeigerCounter(Player player) {
        return TrinketsApi.getAttachment(player).isEquipped(Registration.GEIGER_COUNTER.get());
    }

    public static boolean hasActiveDosimeter(Player player) {
        return TrinketsApi.getAttachment(player).isEquipped(Registration.DOSIMETER.get());
    }

    public static Optional<ItemStack> findGasmask(Player player, Predicate<ItemStack> predicate) {
        return findHeadItem(player, stack -> stack.is(Registration.GASMASK.get()) && predicate.test(stack), false)
                .map(TrinketSlotAccess::get);
    }

    public static Optional<TrinketSlotAccess> findHeadItem(LivingEntity entity, Predicate<ItemStack> predicate, boolean visible) {
        var attachment = TrinketsApi.getAttachment(entity);
        for (String id : List.of("head/hat", "head/face")) {
            var inventory = attachment.getInventory(id);
            if (inventory == null) {
                continue;
            }
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                var slot = inventory.getSlotAccess(i);
                if (slot != null && (!visible || slot.isVisible()) && predicate.test(slot.get())) {
                    return Optional.of(slot);
                }
            }
        }
        return Optional.empty();
    }
}
