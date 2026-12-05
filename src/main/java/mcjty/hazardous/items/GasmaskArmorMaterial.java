package mcjty.hazardous.items;

import mcjty.hazardous.Hazardous;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Map;

public class GasmaskArmorMaterial {

    public static final int DURABILITY = 800;
    private static final Identifier GASMASK = Identifier.fromNamespaceAndPath(Hazardous.MODID, "gasmask");
    public static final ArmorMaterial MATERIAL = new ArmorMaterial(1, Map.of(ArmorType.HELMET, 1), 5,
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0f, 0.0f, TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Hazardous.MODID, "gasmask_repair_materials")),
            ResourceKey.create(EquipmentAssets.ROOT_ID, GASMASK));

}
