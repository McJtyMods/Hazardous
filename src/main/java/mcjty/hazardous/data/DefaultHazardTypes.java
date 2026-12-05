package mcjty.hazardous.data;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.data.objects.HazardType;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;

public class DefaultHazardTypes {

    public static final Map<ResourceLocation, HazardType> DEFAULT_HAZARD_TYPES = Map.of(
            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "solar_burn"),
            new HazardType(
                    new HazardType.Blocking.SimpleOcclusion(
                            0.6,
                            0.75,
                            true),
                    new HazardType.Exposure(
                            20,
                            true,
                            true,
                            120.0,
                            0.02/20.0
                    ),
                    List.of(
                            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "solar_weakness"),
                            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "solar_ignite"),
                            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "solar_darken")
                    ),
                    ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "solar_burn_resistance")
            ),
            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "radioactive_type"),
            new HazardType(
                    new HazardType.Blocking.Absorption(
                            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "absorption_hints"),
                            0.2,
                            List.of(
                                    new HazardType.Blocking.Absorption.BlockEntry(ResourceLocation.fromNamespaceAndPath("minecraft", "obsidian"), 0.75),
                                    new HazardType.Blocking.Absorption.BlockEntry(ResourceLocation.fromNamespaceAndPath("minecraft", "crying_obsidian"), 0.85)
                            ),
                            List.of()),
                    new HazardType.Exposure(
                            10,
                            true,
                            false,
                            200.0,
                            0.04/20.0
                    ),
                    List.of(
                            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "radiation_damage"),
                            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "radiation_shake"),
                            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "radiation_warp")
                    ),
                    ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "radioactive_type_resistance")
            ),
            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "lostcity_radiation"),
            new HazardType(
                    new HazardType.Blocking.Absorption(
                            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "absorption_hints"),
                            0.2,
                            List.of(
                                    new HazardType.Blocking.Absorption.BlockEntry(ResourceLocation.fromNamespaceAndPath("minecraft", "obsidian"), 0.75),
                                    new HazardType.Blocking.Absorption.BlockEntry(ResourceLocation.fromNamespaceAndPath("minecraft", "crying_obsidian"), 0.85)
                            ),
                            List.of()),
                    new HazardType.Exposure(
                            10,
                            true,
                            false,
                            200.0,
                            0.04/20.0
                    ),
                    List.of(
                            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "radiation_damage"),
                            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "radiation_warp")
                    ),
                    ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "lostcity_radiation_resistance")
            ),
            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "lava_heat"),
            new HazardType(
                    new HazardType.Blocking.Absorption(
                            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "absorption_hints"),
                            0.2,
                            List.of(
                                    new HazardType.Blocking.Absorption.BlockEntry(ResourceLocation.fromNamespaceAndPath("minecraft", "obsidian"), 0.75),
                                    new HazardType.Blocking.Absorption.BlockEntry(ResourceLocation.fromNamespaceAndPath("minecraft", "crying_obsidian"), 0.85)
                            ),
                            List.of()),
                    new HazardType.Exposure(
                            10,
                            false,
                            false,
                            0.0,
                            0.0
                    ),
                    List.of(
                            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "lava_fire_damage"),
                            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "lava_blur")
                    ),
                    ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "lava_heat_resistance")
            )
    );
}
