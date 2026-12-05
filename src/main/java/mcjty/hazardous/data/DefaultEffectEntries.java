package mcjty.hazardous.data;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.data.objects.Action;
import mcjty.hazardous.data.objects.ClientFxId;
import mcjty.hazardous.data.objects.EffectEntry;
import mcjty.hazardous.data.objects.Scaling;
import mcjty.hazardous.data.objects.Trigger;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;

import java.util.Map;

/**
 * Some example effect entries used for datagen. These are generic and meant to
 * pair with the example hazard types and sources defined in this module.
 */
public class DefaultEffectEntries {

    public static final Map<ResourceLocation, EffectEntry> DEFAULT_EFFECT_ENTRIES = Map.of(
            // Mild weakness when solar burn is noticeable
            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "solar_weakness"),
            new EffectEntry(
                    new Trigger.Threshold(0.05, 0.01),
                    new Action.Potion(
                            effect("minecraft", "weakness"),
                            200,
                            0,
                            false,
                            true,
                            true,
                            new Scaling.Constant(1.0)
                    )
            ),

            // Set player on fire a bit when solar burn is strong
            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "solar_ignite"),
            new EffectEntry(
                    new Trigger.Threshold(0.2, 0.02),
                    new Action.Fire(
                            2,
                            new Scaling.Linear01(0.2, 1.0)
                    )
            ),

            // Solar burn can temporarily darken vision
            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "solar_darken"),
            new EffectEntry(
                    new Trigger.Threshold(0.12, 0.01),
                    new Action.ClientFx(
                            ClientFxId.DARKEN,
                            new Scaling.Linear01(0.12, 1.0),
                            35
                    )
            ),

            // Radiation causes magic damage scaling with intensity
            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "radiation_damage"),
            new EffectEntry(
                    new Trigger.Range(0.10, 1.0),
                    new Action.Damage(
                            damageType("minecraft", "magic"),
                            1.0,
                            new Scaling.Linear01(0.10, 1.0)
                    )
            ),

            // Intense radiation can shake the camera
            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "radiation_shake"),
            new EffectEntry(
                    new Trigger.Threshold(0.30, 0.02),
                    new Action.ClientFx(
                            ClientFxId.SHAKE,
                            new Scaling.Linear01(0.30, 1.0),
                            18
                    )
            ),

            // Intense radiation can warp player vision
            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "radiation_warp"),
            new EffectEntry(
                    new Trigger.Threshold(0.45, 0.02),
                    new Action.ClientFx(
                            ClientFxId.WARP,
                            new Scaling.Linear01(0.45, 1.0),
                            24
                    )
            ),

            // Heat haze around lava can blur vision
            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "lava_blur"),
            new EffectEntry(
                    new Trigger.Threshold(0.25, 0.03),
                    new Action.ClientFx(
                            ClientFxId.BLUR,
                            new Scaling.Linear01(0.25, 1.0),
                            16
                    )
            ),

            // Fire damage near lava
            ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "lava_fire_damage"),
            new EffectEntry(
                    new Trigger.Range(0.10, 1.0),
                    new Action.Damage(
                            damageType("minecraft", "on_fire"),
                            1.0,
                            new Scaling.Linear01(0.05, 1.0)
                    )
            )
    );

    private static Holder<MobEffect> effect(String namespace, String path) {
        return BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath(namespace, path)).orElseThrow();
    }

    private static ResourceKey<DamageType> damageType(String namespace, String path) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(namespace, path));
    }
}
