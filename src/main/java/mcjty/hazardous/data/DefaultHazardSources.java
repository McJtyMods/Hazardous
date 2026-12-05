package mcjty.hazardous.data;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.data.objects.HazardSource;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DefaultHazardSources {

    public static final Map<Identifier, HazardSource> DEFAULT_HAZARD_SOURCES = Map.of(
            Identifier.fromNamespaceAndPath(Hazardous.MODID, "overworld_solar"),
            new HazardSource(
                    Identifier.fromNamespaceAndPath(Hazardous.MODID, "solar_burn"),
                    HazardSource.Falloff.None.INSTANCE,
                    new HazardSource.Transmission.Sky(
                            0.12,
                            true,
                            0.25,
                            0.1,
                            0.0,
                            0.05),
                    new HazardSource.Association.Level(Identifier.fromNamespaceAndPath("minecraft", "overworld"))
            ),
            Identifier.fromNamespaceAndPath(Hazardous.MODID, "radioactive_zombie"),
            new HazardSource(
                    Identifier.fromNamespaceAndPath(Hazardous.MODID, "radioactive_type"),
                    new HazardSource.Falloff.Exponential(0.18),
                    new HazardSource.Transmission.Point(
                            1.0,
                            12,
                            true,
                            0.05),
                    new HazardSource.Association.EntityType(List.of(Identifier.fromNamespaceAndPath("minecraft", "zombie")), List.of())
            ),
            Identifier.fromNamespaceAndPath(Hazardous.MODID, "lostcity_buildings"),
            new HazardSource(
                    Identifier.fromNamespaceAndPath(Hazardous.MODID, "lostcity_radiation"),
                    HazardSource.Falloff.None.INSTANCE,
                    new HazardSource.Transmission.Sky(
                            0.03,
                            false,
                            1.0,
                            1.0,
                            1.0,
                            1.0),
                    HazardSource.Association.City.INSTANCE
            ),
            Identifier.fromNamespaceAndPath(Hazardous.MODID, "lava_bucket"),
            new HazardSource(
                    Identifier.fromNamespaceAndPath(Hazardous.MODID, "lava_heat"),
                    HazardSource.Falloff.Linear.INSTANCE,
                    new HazardSource.Transmission.Point(
                            0.8,
                            4,
                            false,
                            0.0),
                    new HazardSource.Association.Item(
                            List.of(new HazardSource.Association.Item.ItemStackPredicate(Identifier.fromNamespaceAndPath("minecraft", "lava_bucket"), false, 1, Optional.empty())))
            ),
            Identifier.fromNamespaceAndPath(Hazardous.MODID, "dropped_lava_bucket"),
            new HazardSource(
                    Identifier.fromNamespaceAndPath(Hazardous.MODID, "lava_heat"),
                    HazardSource.Falloff.Linear.INSTANCE,
                    new HazardSource.Transmission.Point(
                            0.8,
                            4,
                            false,
                            0.0),
                    new HazardSource.Association.EntityType(
                            List.of(Identifier.fromNamespaceAndPath("minecraft", "item")),
                            List.of(new HazardSource.Association.Item.ItemStackPredicate(Identifier.fromNamespaceAndPath("minecraft", "lava_bucket"), false, 1, Optional.empty())))
            ),
            Identifier.fromNamespaceAndPath(Hazardous.MODID, "near_lava"),
            new HazardSource(
                    Identifier.fromNamespaceAndPath(Hazardous.MODID, "lava_heat"),
                    HazardSource.Falloff.Linear.INSTANCE,
                    new HazardSource.Transmission.Point(
                            0.8,
                            32,
                            false,
                            0.0),
                    new HazardSource.Association.Block(Identifier.fromNamespaceAndPath("minecraft", "lava"), false)
            )
    );
}
