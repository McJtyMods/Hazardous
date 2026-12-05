package mcjty.hazardous.data;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.data.objects.HazardType;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;

public class DefaultHazardTypes {

    public static final Map<Identifier, HazardType> DEFAULT_HAZARD_TYPES = Map.of(
            Identifier.fromNamespaceAndPath(Hazardous.MODID, "solar_burn"),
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
                            Identifier.fromNamespaceAndPath(Hazardous.MODID, "solar_weakness"),
                            Identifier.fromNamespaceAndPath(Hazardous.MODID, "solar_ignite"),
                            Identifier.fromNamespaceAndPath(Hazardous.MODID, "solar_darken")
                    ),
                    Identifier.fromNamespaceAndPath(Hazardous.MODID, "solar_burn_resistance")
            ),
            Identifier.fromNamespaceAndPath(Hazardous.MODID, "radioactive_type"),
            new HazardType(
                    new HazardType.Blocking.Absorption(
                            Identifier.fromNamespaceAndPath(Hazardous.MODID, "absorption_hints"),
                            0.2,
                            List.of(
                                    new HazardType.Blocking.Absorption.BlockEntry(Identifier.fromNamespaceAndPath("minecraft", "obsidian"), 0.75),
                                    new HazardType.Blocking.Absorption.BlockEntry(Identifier.fromNamespaceAndPath("minecraft", "crying_obsidian"), 0.85)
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
                            Identifier.fromNamespaceAndPath(Hazardous.MODID, "radiation_damage"),
                            Identifier.fromNamespaceAndPath(Hazardous.MODID, "radiation_shake"),
                            Identifier.fromNamespaceAndPath(Hazardous.MODID, "radiation_warp")
                    ),
                    Identifier.fromNamespaceAndPath(Hazardous.MODID, "radioactive_type_resistance")
            ),
            Identifier.fromNamespaceAndPath(Hazardous.MODID, "lostcity_radiation"),
            new HazardType(
                    new HazardType.Blocking.Absorption(
                            Identifier.fromNamespaceAndPath(Hazardous.MODID, "absorption_hints"),
                            0.2,
                            List.of(
                                    new HazardType.Blocking.Absorption.BlockEntry(Identifier.fromNamespaceAndPath("minecraft", "obsidian"), 0.75),
                                    new HazardType.Blocking.Absorption.BlockEntry(Identifier.fromNamespaceAndPath("minecraft", "crying_obsidian"), 0.85)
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
                            Identifier.fromNamespaceAndPath(Hazardous.MODID, "radiation_damage"),
                            Identifier.fromNamespaceAndPath(Hazardous.MODID, "radiation_warp")
                    ),
                    Identifier.fromNamespaceAndPath(Hazardous.MODID, "lostcity_radiation_resistance")
            ),
            Identifier.fromNamespaceAndPath(Hazardous.MODID, "lava_heat"),
            new HazardType(
                    new HazardType.Blocking.Absorption(
                            Identifier.fromNamespaceAndPath(Hazardous.MODID, "absorption_hints"),
                            0.2,
                            List.of(
                                    new HazardType.Blocking.Absorption.BlockEntry(Identifier.fromNamespaceAndPath("minecraft", "obsidian"), 0.75),
                                    new HazardType.Blocking.Absorption.BlockEntry(Identifier.fromNamespaceAndPath("minecraft", "crying_obsidian"), 0.85)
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
                            Identifier.fromNamespaceAndPath(Hazardous.MODID, "lava_fire_damage"),
                            Identifier.fromNamespaceAndPath(Hazardous.MODID, "lava_blur")
                    ),
                    Identifier.fromNamespaceAndPath(Hazardous.MODID, "lava_heat_resistance")
            )
    );
}
