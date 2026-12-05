package mcjty.hazardous.items;

import mcjty.hazardous.Hazardous;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;
import java.util.Map;

public class GasmaskArmorMaterial {

    public static final int DURABILITY = 800;

    public static ArmorMaterial create() {
        return new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 1), 5, SoundEvents.ARMOR_EQUIP_LEATHER,
                () -> Ingredient.EMPTY, List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "gasmask"))), 0.0f, 0.0f);
    }
}
