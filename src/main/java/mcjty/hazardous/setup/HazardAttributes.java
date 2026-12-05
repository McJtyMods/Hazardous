package mcjty.hazardous.setup;

import mcjty.hazardous.Hazardous;
import mcjty.hazardous.data.DefaultHazardTypes;
import mcjty.hazardous.data.objects.HazardType;
import mcjty.lib.setup.DeferredHolder;
import mcjty.lib.setup.DeferredRegister;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;

public class HazardAttributes {

    private static final double MIN_RESISTANCE = 0.0;
    private static final double MAX_RESISTANCE = 1.0;

    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, Hazardous.MODID);
    private static final Map<Identifier, DeferredHolder<Attribute, Attribute>> DEFAULT_RESISTANCE_ATTRIBUTES = new LinkedHashMap<>();

    static {
        for (Identifier hazardTypeId : DefaultHazardTypes.DEFAULT_HAZARD_TYPES.keySet()) {
            Identifier attributeId = getDefaultResistanceAttributeId(hazardTypeId);
            DEFAULT_RESISTANCE_ATTRIBUTES.put(hazardTypeId,
                    ATTRIBUTES.register(attributeId.getPath(), () -> createResistanceAttribute(attributeId)));
        }
    }

    public static void register() {
        ATTRIBUTES.register();
        FabricDefaultAttributeRegistry.MODIFY.register(context -> context.modify(EntityTypes.PLAYER,
                (type, attributes) -> addPlayerAttributes(attributes)));
    }

    private static Attribute createResistanceAttribute(Identifier attributeId) {
        return new RangedAttribute("attribute.name." + attributeId.getNamespace() + "." + attributeId.getPath(),
                0.0, MIN_RESISTANCE, MAX_RESISTANCE).setSyncable(true);
    }

    private static void addPlayerAttributes(AttributeSupplier.Builder attributes) {
        for (DeferredHolder<Attribute, Attribute> attribute : DEFAULT_RESISTANCE_ATTRIBUTES.values()) {
            attributes.add(BuiltInRegistries.ATTRIBUTE.get(attribute.getId()).orElseThrow());
        }
    }

    public static double applyResistance(Player player, Identifier hazardTypeId, HazardType hazardType, double exposure) {
        if (exposure <= 0.0) {
            return 0.0;
        }
        Holder<Attribute> attribute = resolveResistanceAttribute(hazardTypeId, hazardType);
        if (attribute == null) {
            return exposure;
        }
        double resistance = Mth.clamp(player.getAttributeValue(attribute), MIN_RESISTANCE, MAX_RESISTANCE);
        if (resistance <= 0.0) {
            return exposure;
        }
        return exposure * (1.0 - resistance);
    }

    @Nullable
    public static Holder<Attribute> resolveResistanceAttribute(Identifier hazardTypeId, HazardType hazardType) {
        Identifier attributeId = resolveResistanceAttributeId(hazardTypeId, hazardType);
        if (attributeId == null) {
            return null;
        }
        return BuiltInRegistries.ATTRIBUTE.get(attributeId).orElse(null);
    }

    @Nullable
    public static Identifier resolveResistanceAttributeId(Identifier hazardTypeId, HazardType hazardType) {
        Identifier attributeId = hazardType.resistanceAttribute();
        if (attributeId == null) {
            DeferredHolder<Attribute, Attribute> attribute = DEFAULT_RESISTANCE_ATTRIBUTES.get(hazardTypeId);
            return attribute == null ? null : attribute.getId();
        }
        return attributeId;
    }

    public static Identifier getDefaultResistanceAttributeId(Identifier hazardTypeId) {
        return Identifier.fromNamespaceAndPath(Hazardous.MODID, hazardTypeId.getPath() + "_resistance");
    }

    public static Collection<Identifier> getBuiltInHazardTypesWithResistanceAttributes() {
        return DEFAULT_RESISTANCE_ATTRIBUTES.keySet();
    }
}
