package mcjty.hazardous.client;

import mcjty.hazardous.compat.CuriosCompat;
import mcjty.hazardous.setup.Config;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.fml.ModList;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class CuriosHelmetRenderOverride {

    public static boolean shouldHideDefaultHelmet(LivingEntity livingEntity, EquipmentSlot slot) {
        if (slot != EquipmentSlot.HEAD || !Config.CURIOS_HEAD_OVERRIDE_HELMET_RENDER.get() || !ModList.get().isLoaded("curios")) {
            return false;
        }
        return CuriosCompat.findFirstHeadOrFaceCurio(livingEntity, CuriosHelmetRenderOverride::shouldOverrideHelmetRender)
                .filter(slotResult -> slotResult.slotContext().visible())
                .isPresent();
    }

    private static boolean shouldOverrideHelmetRender(ItemStack stack) {
        Equippable equipment = stack.get(DataComponents.EQUIPPABLE);
        if (equipment == null || equipment.slot() != EquipmentSlot.HEAD) {
            return false;
        }
        return ICurioRenderer.getOrNull(stack) != null;
    }
}
