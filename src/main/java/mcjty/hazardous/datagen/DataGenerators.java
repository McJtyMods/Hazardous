package mcjty.hazardous.datagen;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.blocks.RadiationPurifierBaseBlock;
import mcjty.hazardous.blocks.RadiationPurifierControllerBlock;
import mcjty.hazardous.data.DefaultEffectEntries;
import mcjty.hazardous.data.DefaultHazardSources;
import mcjty.hazardous.data.DefaultHazardTypes;
import mcjty.hazardous.data.objects.EffectEntry;
import mcjty.hazardous.data.objects.HazardSource;
import mcjty.hazardous.data.objects.HazardType;
import mcjty.hazardous.setup.Registration;
import mcjty.lib.datagen.DataGen;
import mcjty.lib.datagen.Dob;
import mcjty.lib.datagen.model.ConfiguredModel;
import mcjty.lib.datagen.model.ModelFile;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;
import java.util.stream.Collectors;

import static mcjty.lib.setup.Registration.ITEM_ENERGY;

public class DataGenerators {

    private static final TagKey<Item> TRINKETS_NECKLACE_TAG = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("trinkets", "chest/necklace"));
    private static final TagKey<Item> TRINKETS_HEAD_TAG = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("trinkets", "head/hat"));
    private static final TagKey<Item> TRINKETS_FACE_TAG = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("trinkets", "head/face"));

    private static final TagKey<Block> BLOCKS_MOTION_NO_LEAVES = TagKey.create(Registries.BLOCK,
            Identifier.withDefaultNamespace("blocks_motion_no_leaves"));

    public static void datagen(DataGen dataGen, HolderLookup.Provider lookup) {
        dataGen.addCodecProvider("hazardtypes", Hazardous.MODID + "/hazardtypes", HazardType.CODEC);
        dataGen.addCodecProvider("hazardsources", Hazardous.MODID + "/hazardsources", HazardSource.CODEC);
        dataGen.addCodecProvider("effectentries", Hazardous.MODID + "/effectentries", EffectEntry.CODEC);
        dataGen.add(
                Dob.builder()
                        .holderLookup("hazardtypes", lookup)
                        .codecObjectSupplier("hazardtypes", () -> DefaultHazardTypes.DEFAULT_HAZARD_TYPES.entrySet().stream()
                                .map(entry -> Pair.of(entry.getKey(), entry.getValue()))
                                .collect(Collectors.toMap(Pair::getLeft, Pair::getRight))),
                Dob.builder()
                        .holderLookup("hazardsources", lookup)
                        .codecObjectSupplier("hazardsources", () -> DefaultHazardSources.DEFAULT_HAZARD_SOURCES.entrySet().stream()
                                .map(entry -> Pair.of(entry.getKey(), entry.getValue()))
                                .collect(Collectors.toMap(Pair::getLeft, Pair::getRight))),
                Dob.builder()
                        .holderLookup("effectentries", lookup)
                        .codecObjectSupplier("effectentries", () -> DefaultEffectEntries.DEFAULT_EFFECT_ENTRIES.entrySet().stream()
                                .map(entry -> Pair.of(entry.getKey(), entry.getValue()))
                                .collect(Collectors.toMap(Pair::getLeft, Pair::getRight))),
                Dob.builder()
                        .message("attribute.name.hazardous.solar_burn_resistance", "Solar Resistance"),
                Dob.builder()
                        .message("attribute.name.hazardous.radioactive_type_resistance", "Radiation Resistance"),
                Dob.builder()
                        .message("attribute.name.hazardous.lostcity_radiation_resistance", "Lost City Radiation Resistance"),
                Dob.builder()
                        .message("attribute.name.hazardous.lava_heat_resistance", "Heat Resistance"),
                Dob.builder()
                        .message("effect.hazardous.hazard_immunity", "Hazard Immunity"),
                Dob.builder()
                        .message("hazardtype.hazardous.lava_heat", "Heat"),
                Dob.builder()
                        .message("hazardtype.hazardous.lostcity_radiation", "Lost City Radiation"),
                Dob.builder()
                        .message("hazardtype.hazardous.radioactive_type", "Radiation"),
                Dob.builder()
                        .message("hazardtype.hazardous.solar_burn", "Solar Burn"),
                Dob.builder()
                        .message("itemGroup." + Hazardous.MODID, "Hazardous"),
                Dob.builder()
                        .message("hazardous.datapack.hazardtype.resistance_attribute", "Resistance Attribute"),
                Dob.builder()
                        .message("message.hazardous.emission.carried", "Emissions when carried:"),
                Dob.builder()
                        .message("message.hazardous.protection.worn", "Hazard protection when worn:"),
                Dob.builder()
                        .message("message.hazardous.protection.type", "Protects: %s"),
                Dob.builder()
                        .message("message.hazardous.protection.level", "Protection: %.0f%%"),
                Dob.builder()
                        .message("message.hazardous.protection.durability", "Uses 1 durability per protection application"),
                Dob.builder()
                        .message("message.hazardous.protection.low_durability", "Warning: %s has less than 10%% durability remaining!"),
                Dob.builder()
                        .message("command.hazardous.dose.accumulate", "Accumulated hazard dose for you:"),
                Dob.builder()
                        .message("command.hazardous.dose.failure", "No dose data available"),
                Dob.builder()
                        .message("command.hazardous.radiationhere.header", "Hazard radiation at your position:"),
                Dob.builder()
                        .message("command.hazardous.resetdose.global", "Hazard dose reset."),
                Dob.builder()
                        .message("command.hazardous.resetdose.player", "Hazard dose reset for %s."),
                Dob.builder()
                        .message("command.hazardous.resetresistances.global", "Hazard resistances reset."),
                Dob.builder()
                        .message("command.hazardous.resetresistances.player", "Hazard resistances reset for %s."),
                Dob.builder()
                        .message("command.hazardous.resistances.attributes", "Player resistance attributes:"),
                Dob.builder()
                        .message("gui.hazardous.radiation_purifier", "Radiation Purifier"),
                Dob.builder()
                        .message("gui.hazardous.radiation_purifier.active", "Status: Active"),
                Dob.builder()
                        .message("gui.hazardous.radiation_purifier.no_power", "Status: Insufficient power"),
                Dob.builder()
                        .message("gui.hazardous.radiation_purifier.unformed", "Status: Base missing"),
                Dob.builder()
                        .message("gui.hazardous.radiation_purifier.radius", "Immunity radius: %s blocks"),
                Dob.builder()
                        .message("gui.hazardous.radiation_purifier.scan_interval", "Player scan interval: %s ticks"),
                Dob.blockBuilder(Registration.RADIATION_PURIFIER_CONTROLLER)
                        .name("Radiation Purifier Controller")
                        .ironPickaxeTags()
                        .blockTags(List.of(BLOCKS_MOTION_NO_LEAVES))
                        .parentedItem("block/radiation_purifier_controller")
                        .standardLoot(ITEM_ENERGY.get())
                        .blockState(provider -> {
                            ModelFile placeholder = provider.models().cubeAll("radiation_purifier_controller",
                                    provider.modLoc("block/radiation_purifier_controller"));
                            ModelFile inactive = provider.models().getExistingFile(provider.modLoc("block/radiation_purifier_static"));
                            ModelFile active = provider.models().getExistingFile(provider.modLoc("block/radiation_purifier_active"));
                            provider.getVariantBuilder(Registration.RADIATION_PURIFIER_CONTROLLER.get()).forAllStates(state -> {
                                ModelFile model = !state.getValue(RadiationPurifierControllerBlock.FORMED)
                                        ? placeholder
                                        : state.getValue(RadiationPurifierControllerBlock.ACTIVE) ? active : inactive;
                                return ConfiguredModel.builder()
                                        .modelFile(model)
                                        .rotationY(purifierRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING)))
                                        .build();
                            });
                        })
                        .recipeConsumer(() -> output -> ShapedRecipeBuilder.shaped(DataGen.recipeItems(), RecipeCategory.MISC, Registration.RADIATION_PURIFIER_CONTROLLER.get())
                                        .define('O', Items.OBSIDIAN)
                                        .define('N', Items.NETHERITE_INGOT)
                                        .define('X', Items.DIAMOND_BLOCK)
                                        .define('S', Items.NETHER_STAR)
                                        .define('C', Items.COMPARATOR)
                                        .unlockedBy("has_nether_star", InventoryChangeTrigger.TriggerInstance.hasItems(Items.NETHER_STAR))
                                .pattern("NXN")
                                .pattern("CSC")
                                .pattern("OXO")
                                .save(output)),
                Dob.blockBuilder(Registration.RADIATION_PURIFIER_BASE)
                        .name("Radiation Purifier Base")
                        .ironPickaxeTags()
                        .blockTags(List.of(BLOCKS_MOTION_NO_LEAVES))
                        .parentedItem("block/radiation_purifier_base")
                        .simpleLoot()
                        .blockState(provider -> {
                            ModelFile placeholder = provider.models().cubeAll("radiation_purifier_base",
                                    provider.modLoc("block/radiation_purifier_base"));
                            ModelFile empty = provider.models().getBuilder("radiation_purifier_empty")
                                    .texture("particle", provider.modLoc("block/radiation_purifier_base"));
                            provider.getVariantBuilder(Registration.RADIATION_PURIFIER_BASE.get()).forAllStates(state ->
                                    ConfiguredModel.builder()
                                            .modelFile(state.getValue(RadiationPurifierBaseBlock.FORMED) ? empty : placeholder)
                                            .rotationY(purifierRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING)))
                                            .build());
                        })
                        .recipeConsumer(() -> output -> ShapedRecipeBuilder.shaped(DataGen.recipeItems(), RecipeCategory.MISC, Registration.RADIATION_PURIFIER_BASE.get())
                                        .define('O', Items.OBSIDIAN)
                                        .define('N', Items.NETHERITE_INGOT)
                                        .define('X', Items.DIAMOND_BLOCK)
                                        .define('M', Items.IRON_BLOCK)
                                        .unlockedBy("has_netherite", InventoryChangeTrigger.TriggerInstance.hasItems(Items.NETHERITE_INGOT))
                                .pattern("ONO")
                                .pattern("XMX")
                                .pattern("OOO")
                                .save(output)),
                Dob.itemBuilder(Registration.GEIGER_COUNTER)
                        .name("Geiger Counter")
                        .generatedItem("item/geigercounter")
                        .keyedMessage("header", "Geiger Counter")
                        .keyedMessage("desc", "Shows ambient hazard intensity")
                        .keyedMessage("hazard_type", "Displayed hazard type: ")
                        .recipeConsumer(() -> output -> ShapedRecipeBuilder.shaped(DataGen.recipeItems(), RecipeCategory.MISC, Registration.GEIGER_COUNTER.get())
                                .define('q', Items.QUARTZ)
                                .define('t', Items.REDSTONE_TORCH)
                                .define('d', Items.DIAMOND)
                                .define('c', Items.COMPARATOR)
                                .define('i', Items.IRON_INGOT)
                                .unlockedBy("has_comparator", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COMPARATOR))
                                .pattern("qtq")
                                .pattern("dcd")
                                .pattern("qiq")
                                .save(output))
                        .itemTags(List.of(TRINKETS_NECKLACE_TAG)),
                Dob.itemBuilder(Registration.DOSIMETER)
                        .name("Dosimeter")
                        .generatedItem("item/dosimeter")
                        .keyedMessage("header", "Dosimeter")
                        .keyedMessage("desc", "Shows your accumulated hazard dose")
                        .keyedMessage("hazard_type", "Displayed hazard type: ")
                        .recipeConsumer(() -> output -> ShapedRecipeBuilder.shaped(DataGen.recipeItems(), RecipeCategory.MISC, Registration.DOSIMETER.get())
                                .define('q', Items.QUARTZ)
                                .define('t', Items.REDSTONE_TORCH)
                                .define('i', Items.IRON_INGOT)
                                .define('c', Items.CLOCK)
                                .define('g', Items.GOLD_INGOT)
                                .unlockedBy("has_clock", InventoryChangeTrigger.TriggerInstance.hasItems(Items.CLOCK))
                                .pattern("qtq")
                                .pattern("ici")
                                .pattern("qgq")
                                .save(output))
                        .itemTags(List.of(TRINKETS_NECKLACE_TAG)),
                Dob.itemBuilder(Registration.FILTER)
                        .name("Filter")
                        .generatedItem("item/filter")
                        .keyedMessage("header", "Gas Mask Filter")
                        .keyedMessage("desc", "Refills a worn gas mask")
                        .keyedMessage("restore", "Durability restored: ")
                        .keyedMessage("rightclick", "Right-click while wearing a gas mask to refill it")
                        .keyedMessage("crafting", "Can also be combined with a damaged gas mask in a crafting grid")
                        .recipeConsumer(() -> output -> ShapedRecipeBuilder.shaped(DataGen.recipeItems(), RecipeCategory.MISC, Registration.FILTER.get())
                                .define('g', Items.GRAVEL)
                                .define('c', Items.CHARCOAL)
                                .define('s', Items.SAND)
                                .unlockedBy("has_charcoal", InventoryChangeTrigger.TriggerInstance.hasItems(Items.CHARCOAL))
                                .pattern("gcg")
                                .pattern("csc")
                                .pattern("gcg")
                                .save(output)),
                Dob.itemBuilder(Registration.GASMASK)
                        .name("Gas Mask")
                        .generatedItem("item/gasmask")
                        .keyedMessage("header", "Gas Mask")
                        .keyedMessage("desc", "Protects against radiation")
                        .keyedMessage("source", "Protected source: ")
                        .keyedMessage("protection", "Protection level: ")
                        .keyedMessage("durability", "At zero durability it stays equipped but provides no protection")
                        .recipeConsumer(() -> output -> ShapedRecipeBuilder.shaped(DataGen.recipeItems(), RecipeCategory.MISC, Registration.GASMASK.get())
                                .define('i', Items.IRON_INGOT)
                                .define('g', Items.GLASS)
                                .define('f', Registration.FILTER.get())
                                .unlockedBy("has_filter", InventoryChangeTrigger.TriggerInstance.hasItems(Registration.FILTER.get()))
                                .pattern("iii")
                                .pattern("gfg")
                                .pattern("iii")
                                .save(output))
                        .itemTags(List.of(TRINKETS_HEAD_TAG, TRINKETS_FACE_TAG)),
                Dob.itemBuilder(Registration.PILLS)
                        .name("Pills")
                        .generatedItem("item/pills")
                        .keyedMessage("header", "Anti-Rad Pills")
                        .keyedMessage("desc", "Reduces accumulated personal dose for one configured resistance attribute")
                        .keyedMessage("attribute", "Target attribute: ")
                        .keyedMessage("heal", "Dose restored per use: ")
                        .keyedMessage("cured", "Dose cured: %s")
                        .keyedMessage("usage", "Right-click to consume and reduce matching dose")
                        .recipeConsumer(() -> output -> ShapedRecipeBuilder.shaped(DataGen.recipeItems(), RecipeCategory.MISC, Registration.PILLS.get())
                                .define('c', Items.CHARCOAL)
                                .define('g', Items.GOLDEN_APPLE)
                                .unlockedBy("has_golden_apple", InventoryChangeTrigger.TriggerInstance.hasItems(Items.GOLDEN_APPLE))
                                .pattern("ccc")
                                .pattern("cgc")
                                .pattern("ccc")
                                .save(output)),
                Dob.itemBuilder(Registration.RESISTANCE_PILLS)
                        .name("Resistance Pills")
                        .generatedItem("item/resistance_pills")
                        .keyedMessage("header", "Resistance Pills")
                        .keyedMessage("desc", "Add temporary resistance when eaten")
                        .keyedMessage("attribute", "Granted attribute: ")
                        .keyedMessage("amount", "Amount per use: ")
                        .keyedMessage("duration", "Duration per use: ")
                        .keyedMessage("max_stacks", "Active stack limit reached")
                        .keyedMessage("hud_title", "Resistance Active")
                        .keyedMessage("usage", "Eat to temporarily raise resistance")
                        .recipeConsumer(() -> output -> ShapedRecipeBuilder.shaped(DataGen.recipeItems(), RecipeCategory.MISC, Registration.RESISTANCE_PILLS.get())
                                .define('p', Registration.PILLS.get())
                                .define('q', Items.QUARTZ)
                                .define('g', Items.GOLD_INGOT)
                                .unlockedBy("has_pills", InventoryChangeTrigger.TriggerInstance.hasItems(Registration.PILLS.get()))
                                .pattern(" q ")
                                .pattern("gpg")
                                .pattern(" g ")
                                .save(output))
        );
    }

    private static int purifierRotation(Direction facing) {
        return switch (facing) {
            case EAST -> 0;
            case SOUTH -> 90;
            case WEST -> 180;
            case NORTH -> 270;
            default -> 0;
        };
    }
}
