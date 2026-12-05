package mcjty.hazardous.setup;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.blocks.RadiationPurifierBaseBlock;
import mcjty.hazardous.blocks.RadiationPurifierControllerBlock;
import mcjty.hazardous.blocks.RadiationPurifierControllerBlockEntity;
import mcjty.hazardous.data.CustomRegistries;
import mcjty.hazardous.effects.HazardImmunityEffect;
import mcjty.hazardous.items.DosimeterItem;
import mcjty.hazardous.items.FilterItem;
import mcjty.hazardous.items.GasmaskArmorMaterial;
import mcjty.hazardous.items.GasmaskItem;
import mcjty.hazardous.items.GeigerCounterItem;
import mcjty.hazardous.items.PillsItem;
import mcjty.hazardous.items.ResistancePillsItem;
import mcjty.hazardous.recipes.GasmaskFilterRecipe;
import mcjty.lib.api.container.CapabilityContainerProvider;
import mcjty.lib.container.GenericContainer;
import mcjty.lib.setup.DeferredBlocks;
import mcjty.lib.setup.DeferredItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class Registration {

    public static final DeferredItems ITEMS = DeferredItems.create(Hazardous.MODID);
    public static final DeferredBlocks BLOCKS = DeferredBlocks.create(Hazardous.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, Hazardous.MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, Hazardous.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, Hazardous.MODID);
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, Hazardous.MODID);
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, Hazardous.MODID);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, Hazardous.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Hazardous.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GASMASK_MATERIAL = ARMOR_MATERIALS.register("gasmask", GasmaskArmorMaterial::create);

    public static final DeferredItem<GeigerCounterItem> GEIGER_COUNTER = ITEMS.register("geiger_counter", tab(GeigerCounterItem::new));
    public static final DeferredItem<DosimeterItem> DOSIMETER = ITEMS.register("dosimeter", tab(DosimeterItem::new));
    public static final DeferredItem<GasmaskItem> GASMASK = ITEMS.register("gasmask", tab(GasmaskItem::new));
    public static final DeferredItem<FilterItem> FILTER = ITEMS.register("filter", tab(FilterItem::new));
    public static final DeferredItem<PillsItem> PILLS = ITEMS.register("pills", tab(PillsItem::new));
    public static final DeferredItem<ResistancePillsItem> RESISTANCE_PILLS = ITEMS.register("resistance_pills", tab(ResistancePillsItem::new));

    public static final DeferredBlock<RadiationPurifierControllerBlock> RADIATION_PURIFIER_CONTROLLER =
            BLOCKS.register("radiation_purifier_controller", RadiationPurifierControllerBlock::new);
    public static final DeferredItem<Item> RADIATION_PURIFIER_CONTROLLER_ITEM = ITEMS.register("radiation_purifier_controller",
            tab(() -> new BlockItem(RADIATION_PURIFIER_CONTROLLER.get(), Hazardous.setup.defaultProperties())));
    public static final DeferredBlock<RadiationPurifierBaseBlock> RADIATION_PURIFIER_BASE =
            BLOCKS.register("radiation_purifier_base", RadiationPurifierBaseBlock::new);
    public static final DeferredItem<Item> RADIATION_PURIFIER_BASE_ITEM = ITEMS.register("radiation_purifier_base",
            tab(() -> new BlockItem(RADIATION_PURIFIER_BASE.get(), Hazardous.setup.defaultProperties())));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadiationPurifierControllerBlockEntity>> RADIATION_PURIFIER_CONTROLLER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("radiation_purifier_controller", () -> BlockEntityType.Builder.of(
                    RadiationPurifierControllerBlockEntity::new, RADIATION_PURIFIER_CONTROLLER.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<GenericContainer>> RADIATION_PURIFIER_MENU =
            MENUS.register("radiation_purifier", GenericContainer::createContainerType);

    public static final DeferredHolder<MobEffect, MobEffect> HAZARD_IMMUNITY = MOB_EFFECTS.register("hazard_immunity", HazardImmunityEffect::new);

    public static final DeferredHolder<SoundEvent, SoundEvent> GEIGER_MEDIUMDOSE = SOUND_EVENTS.register("geiger.mediumdose",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "geiger.mediumdose")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GEIGER_HIGHDOSE = SOUND_EVENTS.register("geiger.highdose",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "geiger.highdose")));
    public static final DeferredHolder<SoundEvent, SoundEvent> DOSIMETER_BEEP = SOUND_EVENTS.register("dosimeter.beep",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "dosimeter.beep")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GASMASK_BREATHING = SOUND_EVENTS.register("gasmask.breathing",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "gasmask.breathing")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GASMASK_CHOKING = SOUND_EVENTS.register("gasmask.choking",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "gasmask.choking")));
    public static final DeferredHolder<SoundEvent, SoundEvent> FILTER_REPLENISH = SOUND_EVENTS.register("filter.replenish",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "filter.replenish")));
    public static final DeferredHolder<SoundEvent, SoundEvent> PILLS_SHOW = SOUND_EVENTS.register("pills.show",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "pills.show")));
    public static final DeferredHolder<SoundEvent, SoundEvent> PILLS_USE = SOUND_EVENTS.register("pills.use",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "pills.use")));

    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<GasmaskFilterRecipe>> GASMASK_FILTER_RECIPE = RECIPE_SERIALIZERS.register("gasmask_filter_refill",
            () -> new SimpleCraftingRecipeSerializer<>(GasmaskFilterRecipe::new));

    public static void register(IEventBus bus) {
        CustomRegistries.init(bus);
        DoseSetup.ATTACHMENTS.register(bus);
        HazardAttributes.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
        RECIPE_SERIALIZERS.register(bus);
        SOUND_EVENTS.register(bus);
        MOB_EFFECTS.register(bus);
        ARMOR_MATERIALS.register(bus);
        TABS.register(bus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(CapabilityContainerProvider.CONTAINER_PROVIDER_CAPABILITY,
                RADIATION_PURIFIER_CONTROLLER_BLOCK_ENTITY.get(), (controller, side) -> controller.getScreenHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, RADIATION_PURIFIER_CONTROLLER_BLOCK_ENTITY.get(),
                (controller, side) -> side == null || side == controller.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING)
                        ? controller.getEnergyStorage() : null);
    }

    public static <T extends Item> Supplier<T> tab(Supplier<T> supplier) {
        return Hazardous.setup.tab(supplier);
    }

    public static DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("hazardous", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + Hazardous.MODID))
            .icon(() -> new ItemStack(GEIGER_COUNTER.get()))
            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
            .displayItems((featureFlags, output) -> {
                Hazardous.setup.populateTab(output);
            })
            .build());

}
