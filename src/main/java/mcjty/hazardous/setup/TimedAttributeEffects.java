package mcjty.hazardous.setup;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import mcjty.hazardous.Hazardous;
import mcjty.hazardous.data.PlayerHazardData;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TimedAttributeEffects {

    public static final Codec<Holder<Attribute>> ATTRIBUTE_CODEC = ResourceLocation.CODEC.comapFlatMap(
            TimedAttributeEffects::decodeAttribute,
            TimedAttributeEffects::encodeAttribute
    );
    public static final Codec<AttributeModifier.Operation> ATTRIBUTE_MODIFIER_OPERATION_CODEC = Codec.STRING.comapFlatMap(
            TimedAttributeEffects::decodeOperation,
            TimedAttributeEffects::encodeOperation
    );

    public static void syncPlayer(Player player, PlayerHazardData store, long gameTime) {
        syncResistancePills(player, store, gameTime);
        syncTimedAttributes(player, store, gameTime);
    }

    private static void syncResistancePills(Player player, PlayerHazardData store, long gameTime) {
        Set<ResourceLocation> trackedAttributes = new HashSet<>(store.getResistancePillAttributeIds());
        Map<ResourceLocation, Double> activeBonuses = store.getActiveResistancePillBonuses(gameTime);
        trackedAttributes.addAll(activeBonuses.keySet());

        for (ResourceLocation attributeId : trackedAttributes) {
            Holder<Attribute> attribute = BuiltInRegistries.ATTRIBUTE.getHolder(attributeId).orElse(null);
            if (attribute == null) {
                continue;
            }

            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) {
                continue;
            }

            ResourceLocation modifierId = getModifierId(attributeId);
            AttributeModifier existing = instance.getModifier(modifierId);
            double amount = activeBonuses.getOrDefault(attributeId, 0.0);
            if (amount <= 0.0) {
                if (existing != null) {
                    instance.removeModifier(modifierId);
                }
                continue;
            }

            if (existing != null
                    && existing.operation() == AttributeModifier.Operation.ADD_VALUE
                    && Double.compare(existing.amount(), amount) == 0) {
                continue;
            }

            if (existing != null) {
                instance.removeModifier(modifierId);
            }
            instance.addTransientModifier(new AttributeModifier(modifierId, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private static void syncTimedAttributes(Player player, PlayerHazardData store, long gameTime) {
        Set<PlayerHazardData.TimedAttributeKey> trackedEffects = new HashSet<>(store.getTimedAttributeKeys());
        Map<PlayerHazardData.TimedAttributeKey, PlayerHazardData.TimedAttributeModifier> activeEffects = getActiveTimedAttributeModifiers(store, gameTime);
        trackedEffects.addAll(activeEffects.keySet());

        for (PlayerHazardData.TimedAttributeKey effectKey : trackedEffects) {
            AttributeInstance instance = player.getAttribute(effectKey.attribute());
            if (instance == null) {
                continue;
            }

            AttributeModifier existing = instance.getModifier(timedModifierId(effectKey.uuid()));
            PlayerHazardData.TimedAttributeModifier activeEffect = activeEffects.get(effectKey);
            if (activeEffect == null) {
                if (existing != null) {
                    instance.removeModifier(timedModifierId(effectKey.uuid()));
                }
                continue;
            }

            if (existing != null
                    && existing.operation() == activeEffect.operation()
                    && Double.compare(existing.amount(), activeEffect.amount()) == 0) {
                continue;
            }

            if (existing != null) {
                instance.removeModifier(timedModifierId(effectKey.uuid()));
            }
            instance.addTransientModifier(new AttributeModifier(timedModifierId(effectKey.uuid()), activeEffect.amount(), activeEffect.operation()));
        }
    }

    public static void clearModifier(Player player, ResourceLocation attributeId) {
        Holder<Attribute> attribute = BuiltInRegistries.ATTRIBUTE.getHolder(attributeId).orElse(null);
        if (attribute == null) {
            return;
        }

        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }

        instance.removeModifier(getModifierId(attributeId));
    }

    public static void clearAllModifiers(Player player, PlayerHazardData store) {
        for (ResourceLocation attributeId : store.getResistancePillAttributeIds()) {
            clearModifier(player, attributeId);
        }
        for (PlayerHazardData.TimedAttributeKey effectKey : store.getTimedAttributeKeys()) {
            clearTimedAttributeModifier(player, effectKey);
        }
    }

    private static DataResult<AttributeModifier.Operation> decodeOperation(String operation) {
        return switch (operation) {
            case "add", "addition" -> DataResult.success(AttributeModifier.Operation.ADD_VALUE);
            case "multiply_base" -> DataResult.success(AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            case "multiply_total" -> DataResult.success(AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            default -> DataResult.error(() -> "Unknown attribute modifier operation '" + operation + "'");
        };
    }

    private static DataResult<Holder<Attribute>> decodeAttribute(ResourceLocation attributeId) {
        Holder<Attribute> attribute = BuiltInRegistries.ATTRIBUTE.getHolder(attributeId).orElse(null);
        if (attribute == null) {
            return DataResult.error(() -> "Unknown attribute '" + attributeId + "'");
        }
        return DataResult.success(attribute);
    }

    private static ResourceLocation encodeAttribute(Holder<Attribute> attribute) {
        ResourceLocation attributeId = attribute.unwrapKey().map(ResourceKey::location).orElse(null);
        if (attributeId == null) {
            throw new IllegalStateException("Cannot encode unregistered attribute " + attribute);
        }
        return attributeId;
    }

    private static String encodeOperation(AttributeModifier.Operation operation) {
        return switch (operation) {
            case ADD_VALUE -> "add";
            case ADD_MULTIPLIED_BASE -> "multiply_base";
            case ADD_MULTIPLIED_TOTAL -> "multiply_total";
        };
    }

    private static Map<PlayerHazardData.TimedAttributeKey, PlayerHazardData.TimedAttributeModifier> getActiveTimedAttributeModifiers(PlayerHazardData store, long gameTime) {
        Map<PlayerHazardData.TimedAttributeKey, PlayerHazardData.TimedAttributeModifier> activeEffects = new java.util.HashMap<>();
        activeEffects.putAll(store.getActiveTimedAttributeEffects(gameTime));
        return activeEffects;
    }

    private static void clearTimedAttributeModifier(Player player, PlayerHazardData.TimedAttributeKey effectKey) {
        AttributeInstance instance = player.getAttribute(effectKey.attribute());
        if (instance == null) {
            return;
        }

        instance.removeModifier(timedModifierId(effectKey.uuid()));
    }

    private static ResourceLocation getModifierId(ResourceLocation attributeId) {
        return ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "resistance_pills/" + attributeId.getNamespace() + "/" + attributeId.getPath());
    }

    private static ResourceLocation timedModifierId(UUID uuid) {
        return ResourceLocation.fromNamespaceAndPath(Hazardous.MODID, "timed_attribute/" + uuid);
    }
}
