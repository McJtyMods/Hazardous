package mcjty.hazardous.data;

import it.unimi.dsi.fastutil.ints.Int2DoubleOpenHashMap;
import mcjty.hazardous.compat.LostCityCompat;
import mcjty.hazardous.data.objects.HazardSource;
import mcjty.hazardous.data.objects.HazardSource.Association.Item.ItemStackPredicate;
import mcjty.hazardous.data.objects.HazardType;
import mcjty.hazardous.setup.Config;
import mcjty.lib.varia.Tools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class HazardManager {

    private static final double MIN_EFFECTIVE_RADIATION = 1.0e-6;
    private static final int OUTSIDE_CITY_SOURCE_SEARCH_RADIUS = 128;
    private static final Map<Pair<ResourceKey<Level>, ResourceLocation>, Double> lastCachedValue = new HashMap<>();
    private static final Map<HazardType.Blocking.Absorption, AbsorptionModel> ABSORPTION_MODELS = new HashMap<>();

    public record TooltipEmission(ResourceLocation hazardTypeId, double intensity) {
    }

    public record ItemEmissionRule(ResourceLocation hazardTypeId, double baseIntensity, List<ItemStackPredicate> stacks) {
    }

    public static double getHazardValue(HazardType type, Level level, Player player) {
        Registry<HazardSource> sources = Tools.getRegistryAccess(level).registryOrThrow(CustomRegistries.HAZARD_SOURCE_REGISTRY_KEY);
        Registry<HazardType> types = Tools.getRegistryAccess(level).registryOrThrow(CustomRegistries.HAZARD_TYPE_REGISTRY_KEY);

        ResourceLocation typeId = types.getKey(type);

        var visitor = new PlayerTickVisitor(player);
        double value = 0.0;
        // Always compute the current exposure value here. Any tick-based throttling is handled by callers.
        for (HazardSource source : sources) {
            ResourceLocation sourceId = sources.getKey(source);
            if (sourceId == null || !Config.isHazardSourceEnabled(sourceId)) {
                continue;
            }
            ResourceLocation hazardId = source.hazardType();
            if (hazardId.equals(typeId)) {
                Double v = source.association().accept(type, visitor.withSource(source));
                if (v != null) {
                    value += v;
                }
            }
        }
        lastCachedValue.put(Pair.of(level.dimension(), typeId), value);
        return value;
    }

    public static double getLastCachedValue(ResourceLocation typeId, Level level) {
        return lastCachedValue.getOrDefault(Pair.of(level.dimension(), typeId), 0.0);
    }

    public static List<ItemEmissionRule> getItemEmissionRules(RegistryAccess registryAccess) {
        Registry<HazardSource> sources = registryAccess.registry(CustomRegistries.HAZARD_SOURCE_REGISTRY_KEY).orElse(null);
        if (sources == null) {
            return List.of();
        }
        List<ItemEmissionRule> rules = new ArrayList<>();
        for (HazardSource source : sources) {
            ResourceLocation sourceId = sources.getKey(source);
            if (sourceId == null || !Config.isHazardSourceEnabled(sourceId)) {
                continue;
            }
            if (!(source.association() instanceof HazardSource.Association.Item association) || association.stacks().isEmpty()) {
                continue;
            }
            double baseIntensity = getBaseIntensity(source.transmission());
            if (baseIntensity > 0.0) {
                rules.add(new ItemEmissionRule(source.hazardType(), baseIntensity, association.stacks()));
            }
        }
        return rules;
    }

    public static List<TooltipEmission> calculateItemEmissions(ItemStack stack, List<ItemEmissionRule> rules) {
        if (stack.isEmpty() || rules.isEmpty()) {
            return List.of();
        }
        Map<ResourceLocation, Double> intensities = new LinkedHashMap<>();
        for (ItemEmissionRule rule : rules) {
            double intensity = rule.baseIntensity() * getMatchingStackMultiplier(stack, rule.stacks());
            if (intensity > 0.0) {
                intensities.merge(rule.hazardTypeId(), intensity, Double::sum);
            }
        }

        return intensities.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(ResourceLocation::toString)))
                .map(entry -> new TooltipEmission(entry.getKey(), entry.getValue()))
                .toList();
    }

    private static double getBaseIntensity(HazardSource.Transmission transmission) {
        if (transmission instanceof HazardSource.Transmission.Point point) {
            return Math.max(0.0, point.baseIntensity());
        }
        if (transmission instanceof HazardSource.Transmission.Contact contact) {
            return Math.max(0.0, contact.baseIntensity());
        }
        return 0.0;
    }

    private static AbsorptionModel getAbsorptionModel(HazardType.Blocking.Absorption absorption) {
        return ABSORPTION_MODELS.computeIfAbsent(absorption, AbsorptionModel::new);
    }

    private static double clampAbsorption(double value) {
        return Mth.clamp(value, 0.0, 1.0);
    }

    private static boolean isChunkLoaded(Level level, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel) {
            ServerChunkCache chunkSource = serverLevel.getChunkSource();
            int x = SectionPos.blockToSectionCoord(pos.getX());
            int z = SectionPos.blockToSectionCoord(pos.getZ());

            if (chunkSource.mainThread != Thread.currentThread()) return chunkSource.hasChunk(x, z);
            return chunkSource.getChunkFutureMainThread(x, z, ChunkStatus.FULL, false).isDone();
        }
        return level.isLoaded(pos);
    }

    private static class PlayerTickVisitor implements HazardSource.Association.Visitor<Double> {
        private final Player player;
        private final double targetX;
        private final double targetZ;
        private final double targetBodyY;
        private final double targetHeadY;
        private HazardSource.Falloff falloff;
        private HazardSource.Transmission transmission;

        public PlayerTickVisitor(Player player) {
            this.player = player;
            this.targetX = player.getX();
            this.targetZ = player.getZ();
            this.targetBodyY = player.getY() + 0.6;
            this.targetHeadY = player.getEyeY();
        }

        public PlayerTickVisitor withSource(HazardSource source) {
            this.falloff = source.falloff();
            this.transmission = source.transmission();
            return this;
        }

        private static double applyFalloff(double base, double d, int maxDistance, HazardSource.Falloff falloff) {
            if (maxDistance > 0 && d > maxDistance) {
                return 0.0;
            }
            return falloff.apply(base, d, maxDistance);
        }

        private double computePointRaw(HazardSource.Transmission.Point t, double d) {
            double atten = t.airAttenuationPerBlock() > 0 ? Math.exp(-t.airAttenuationPerBlock() * d) : 1.0;
            double withFalloff = applyFalloff(t.baseIntensity(), d, t.maxDistance(), falloff);
            double raw = Math.max(0.0, withFalloff * atten);
            if (raw <= MIN_EFFECTIVE_RADIATION) {
                return 0.0;
            }
            return raw;
        }

        private boolean hasLineOfSight(Level level, double sx, double sy, double sz, double ex, double ey, double ez, @Nullable BlockPos ignoredSourceBlock) {
            Vec3 start = new Vec3(sx, sy, sz);
            Vec3 end = new Vec3(ex, ey, ez);
            if (ignoredSourceBlock != null
                    && Mth.floor(sx) == ignoredSourceBlock.getX()
                    && Mth.floor(sy) == ignoredSourceBlock.getY()
                    && Mth.floor(sz) == ignoredSourceBlock.getZ()) {
                start = movePastSourceBlock(start, end, ignoredSourceBlock);
            }
            if (!areTraceChunksLoaded(level, start.x, start.y, start.z, end.x, end.y, end.z)) {
                return false;
            }
            return level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
        }

        private boolean areTraceChunksLoaded(Level level, double sx, double sy, double sz, double ex, double ey, double ez) {
            int x = Mth.floor(sx);
            int y = Mth.floor(sy);
            int z = Mth.floor(sz);
            int endX = Mth.floor(ex);
            int endY = Mth.floor(ey);
            int endZ = Mth.floor(ez);

            BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
            mutable.set(x, y, z);
            if (!isChunkLoaded(level, mutable)) {
                return false;
            }
            if (x == endX && y == endY && z == endZ) {
                return true;
            }

            double dx = ex - sx;
            double dy = ey - sy;
            double dz = ez - sz;

            int stepX = dx > 0 ? 1 : (dx < 0 ? -1 : 0);
            int stepY = dy > 0 ? 1 : (dy < 0 ? -1 : 0);
            int stepZ = dz > 0 ? 1 : (dz < 0 ? -1 : 0);

            double tDeltaX = stepX == 0 ? Double.POSITIVE_INFINITY : 1.0 / Math.abs(dx);
            double tDeltaY = stepY == 0 ? Double.POSITIVE_INFINITY : 1.0 / Math.abs(dy);
            double tDeltaZ = stepZ == 0 ? Double.POSITIVE_INFINITY : 1.0 / Math.abs(dz);

            double tMaxX = stepX == 0 ? Double.POSITIVE_INFINITY
                    : (stepX > 0 ? (x + 1.0 - sx) : (sx - x)) * tDeltaX;
            double tMaxY = stepY == 0 ? Double.POSITIVE_INFINITY
                    : (stepY > 0 ? (y + 1.0 - sy) : (sy - y)) * tDeltaY;
            double tMaxZ = stepZ == 0 ? Double.POSITIVE_INFINITY
                    : (stepZ > 0 ? (z + 1.0 - sz) : (sz - z)) * tDeltaZ;

            int maxSteps = 1 + Math.abs(endX - x) + Math.abs(endY - y) + Math.abs(endZ - z);
            for (int i = 0; i <= maxSteps; i++) {
                if (x == endX && y == endY && z == endZ) {
                    return true;
                }
                if (tMaxX <= tMaxY && tMaxX <= tMaxZ) {
                    x += stepX;
                    tMaxX += tDeltaX;
                } else if (tMaxY <= tMaxZ) {
                    y += stepY;
                    tMaxY += tDeltaY;
                } else {
                    z += stepZ;
                    tMaxZ += tDeltaZ;
                }
                mutable.set(x, y, z);
                if (!isChunkLoaded(level, mutable)) {
                    return false;
                }
            }

            return true;
        }

        private Vec3 movePastSourceBlock(Vec3 start, Vec3 end, BlockPos sourceBlock) {
            double dx = end.x - start.x;
            double dy = end.y - start.y;
            double dz = end.z - start.z;
            if (dx == 0.0 && dy == 0.0 && dz == 0.0) {
                return start;
            }

            double exitT = 1.0;
            if (dx > 0.0) {
                exitT = Math.min(exitT, (sourceBlock.getX() + 1.0 - start.x) / dx);
            } else if (dx < 0.0) {
                exitT = Math.min(exitT, (sourceBlock.getX() - start.x) / dx);
            }
            if (dy > 0.0) {
                exitT = Math.min(exitT, (sourceBlock.getY() + 1.0 - start.y) / dy);
            } else if (dy < 0.0) {
                exitT = Math.min(exitT, (sourceBlock.getY() - start.y) / dy);
            }
            if (dz > 0.0) {
                exitT = Math.min(exitT, (sourceBlock.getZ() + 1.0 - start.z) / dz);
            } else if (dz < 0.0) {
                exitT = Math.min(exitT, (sourceBlock.getZ() - start.z) / dz);
            }

            double t = Mth.clamp(exitT + 1.0e-7, 0.0, 1.0);
            return new Vec3(start.x + dx * t, start.y + dy * t, start.z + dz * t);
        }

        private double applyPointBlocking(HazardType type, Level level, HazardSource.Transmission.Point transmission, double sourceX, double sourceY, double sourceZ, double rawIntensity) {
            return applyPointBlocking(type, level, transmission, sourceX, sourceY, sourceZ, rawIntensity, null);
        }

        private double applyPointBlocking(HazardType type, Level level, HazardSource.Transmission.Point transmission, double sourceX, double sourceY, double sourceZ, double rawIntensity, @Nullable BlockPos ignoredSourceBlock) {
            if (rawIntensity <= MIN_EFFECTIVE_RADIATION) {
                return 0.0;
            }
            if (!(type.blocking() instanceof HazardType.Blocking.Absorption absorption)) {
                boolean bodyVisible = !transmission.requiresLineOfSight() || hasLineOfSight(level, sourceX, sourceY, sourceZ, targetX, targetBodyY, targetZ, ignoredSourceBlock);
                boolean headVisible = !transmission.requiresLineOfSight() || hasLineOfSight(level, sourceX, sourceY, sourceZ, targetX, targetHeadY, targetZ, ignoredSourceBlock);
                if (!bodyVisible && !headVisible) {
                    return 0.0;
                }
                return rawIntensity;
            }
            AbsorptionModel model = getAbsorptionModel(absorption);
            double cutoffFactor = MIN_EFFECTIVE_RADIATION / rawIntensity;
            double bodyFactor = model.lineFactor(level, sourceX, sourceY, sourceZ, targetX, targetBodyY, targetZ, cutoffFactor);
            double headFactor = model.lineFactor(level, sourceX, sourceY, sourceZ, targetX, targetHeadY, targetZ, cutoffFactor);
            double bestFactor = Math.max(bodyFactor, headFactor);
            if (bestFactor <= 0.0) {
                return 0.0;
            }
            return rawIntensity * bestFactor;
        }

        private double applySkyBlocking(HazardType type, Level level, double intensity) {
            if (intensity <= MIN_EFFECTIVE_RADIATION) {
                return 0.0;
            }
            if (!(type.blocking() instanceof HazardType.Blocking.Absorption absorption)) {
                return intensity;
            }
            AbsorptionModel model = getAbsorptionModel(absorption);
            int x = Mth.floor(targetX);
            int z = Mth.floor(targetZ);
            int startY = level.getMaxBuildHeight() - 1;
            if (startY <= Mth.floor(targetHeadY)) {
                return intensity;
            }
            double cutoffFactor = MIN_EFFECTIVE_RADIATION / intensity;
            double bodyFactor = model.verticalFactor(level, x, z, startY, Mth.floor(targetBodyY), cutoffFactor);
            if (bodyFactor <= 0.0) {
                double headFactor = model.verticalFactor(level, x, z, startY, Mth.floor(targetHeadY), cutoffFactor);
                if (headFactor <= 0.0) {
                    return 0.0;
                }
                return intensity * headFactor;
            }
            double headFactor = model.verticalFactor(level, x, z, startY, Mth.floor(targetHeadY), cutoffFactor);
            return intensity * Math.max(bodyFactor, headFactor);
        }

        private double computeSkyIntensity(HazardType type, HazardSource.Transmission.Sky t, Level level, BlockPos playerPos) {
            boolean canSeeSky = level.canSeeSky(playerPos);
            double intensity = t.baseIntensity();
            if (level.isNight()) {
                intensity *= t.nightMultiplier();
            }
            if (level.isThundering()) {
                intensity *= t.thunderMultiplier();
            } else if (level.isRaining()) {
                intensity *= t.rainMultiplier();
            }
            if (t.requiresDirectSky() && !canSeeSky) {
                intensity *= t.indoorLeak();
            }
            intensity = Math.max(0.0, intensity);
            return applySkyBlocking(type, level, intensity);
        }

        @Override
        public Double level(HazardType type, HazardSource.Association.Level a) {
            Level level = player.level();
            ResourceLocation currentLevel = level.dimension().location();
            if (!currentLevel.equals(a.level())) {
                return 0.0;
            }
            return transmission.accept(type, new HazardSource.Transmission.Visitor<>() {
                @Override
                public Double sky(HazardType type, HazardSource.Transmission.Sky t) {
                    return computeSkyIntensity(type, t, level, player.blockPosition());
                }
            });
        }

        @Override
        public Double entityType(HazardType type, HazardSource.Association.EntityType a) {
            if (a.entityTypes().isEmpty()) {
                return 0.0;
            }
            Level level = player.level();
            return transmission.accept(type, new HazardSource.Transmission.Visitor<>() {
                @Override
                public Double point(HazardType type, HazardSource.Transmission.Point t) {
                    double maxDistance = t.maxDistance();
                    if (maxDistance <= 0) {
                        return 0.0;
                    }
                    Map<Entity, Double> entities = getMatchingEntitySources(level, a, player.getBoundingBox().inflate(maxDistance));
                    if (entities.isEmpty()) {
                        return 0.0;
                    }
                    double sum = 0.0;
                    for (Map.Entry<Entity, Double> entry : entities.entrySet()) {
                        Entity entity = entry.getKey();
                        double d = player.distanceTo(entity);
                        if (d > maxDistance) {
                            continue;
                        }
                        double raw = computePointRaw(t, d) * entry.getValue();
                        if (raw <= 0.0) {
                            continue;
                        }
                        double contributed = applyPointBlocking(type, level, t, entity.getX(), entity.getY(0.5), entity.getZ(), raw);
                        if (contributed > MIN_EFFECTIVE_RADIATION) {
                            sum += contributed;
                        }
                    }
                    return sum;
                }

                @Override
                public Double contact(HazardType type, HazardSource.Transmission.Contact t) {
                    Map<Entity, Double> entities = getMatchingEntitySources(level, a, player.getBoundingBox());
                    if (entities.isEmpty()) {
                        return 0.0;
                    }
                    double sum = 0.0;
                    for (Map.Entry<Entity, Double> entry : entities.entrySet()) {
                        Entity entity = entry.getKey();
                        if (player.getBoundingBox().intersects(entity.getBoundingBox())) {
                            sum += t.baseIntensity() * entry.getValue();
                        }
                    }
                    return Math.max(0.0, sum);
                }
            });
        }

        private double getEntityAssociationStackMultiplier(Entity entity, HazardSource.Association.EntityType association) {
            if (!(entity instanceof ItemEntity itemEntity) || association.stacks().isEmpty()) {
                return 1.0;
            }
            return getMatchingStackMultiplier(itemEntity.getItem(), association.stacks());
        }

        private Map<Entity, Double> getMatchingEntitySources(Level level, HazardSource.Association.EntityType association, AABB bounds) {
            Map<Entity, Double> entities = new HashMap<>();
            for (ResourceLocation id : association.entityTypes()) {
                var entityType = ForgeRegistries.ENTITY_TYPES.getValue(id);
                if (entityType == null) {
                    continue;
                }
                for (Entity entity : level.getEntities(entityType, bounds, entity -> entity != player)) {
                    double stackMultiplier = getEntityAssociationStackMultiplier(entity, association);
                    if (stackMultiplier > 0.0) {
                        entities.put(entity, stackMultiplier);
                    }
                }
            }
            return entities;
        }

        @Override
        public Double locations(HazardType type, HazardSource.Association.Locations a) {
            Level level = player.level();
            ResourceLocation currentLevel = level.dimension().location();
            if (!currentLevel.equals(a.level())) {
                return 0.0;
            }
            return transmission.accept(type, new HazardSource.Transmission.Visitor<>() {
                @Override
                public Double point(HazardType type, HazardSource.Transmission.Point t) {
                    double sum = 0.0;
                    for (BlockPos p : a.positions()) {
                        if (!isChunkLoaded(level, p)) {
                            continue;
                        }
                        double x = p.getX() + 0.5;
                        double y = p.getY() + 0.5;
                        double z = p.getZ() + 0.5;
                        double dx = targetX - x;
                        double dy = targetBodyY - y;
                        double dz = targetZ - z;
                        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        double raw = computePointRaw(t, d);
                        if (raw <= 0.0) {
                            continue;
                        }
                        double contributed = applyPointBlocking(type, level, t, x, y, z, raw);
                        if (contributed > MIN_EFFECTIVE_RADIATION) {
                            sum += contributed;
                        }
                    }
                    return sum;
                }

                @Override
                public Double contact(HazardType type, HazardSource.Transmission.Contact t) {
                    return 0.0;
                }
            });
        }

        @Override
        public Double item(HazardType type, HazardSource.Association.Item a) {
            if (a.stacks().isEmpty()) {
                return 0.0;
            }
            Level level = player.level();
            return transmission.accept(type, new HazardSource.Transmission.Visitor<>() {
                @Override
                public Double point(HazardType type, HazardSource.Transmission.Point t) {
                    double maxDistance = t.maxDistance();
                    if (maxDistance <= 0) {
                        return 0.0;
                    }
                    AABB bounds = player.getBoundingBox().inflate(maxDistance);
                    Map<Player, Double> sourcePlayers = new HashMap<>();
                    for (Player candidate : level.players()) {
                        if (candidate.isRemoved()) {
                            continue;
                        }
                        if (!candidate.getBoundingBox().intersects(bounds)) {
                            continue;
                        }
                        if (player.distanceTo(candidate) > maxDistance) {
                            continue;
                        }
                        double stackMultiplier = getItemAssociationStackMultiplier(candidate, a);
                        if (stackMultiplier > 0.0) {
                            sourcePlayers.put(candidate, stackMultiplier);
                        }
                    }
                    if (sourcePlayers.isEmpty()) {
                        return 0.0;
                    }
                    double sum = 0.0;
                    for (Map.Entry<Player, Double> entry : sourcePlayers.entrySet()) {
                        Player sourcePlayer = entry.getKey();
                        double d = player.distanceTo(sourcePlayer);
                        double raw = computePointRaw(t, d) * entry.getValue();
                        if (raw <= 0.0) {
                            continue;
                        }
                        double contributed = applyPointBlocking(type, level, t, sourcePlayer.getX(), sourcePlayer.getY(0.5), sourcePlayer.getZ(), raw);
                        if (contributed > MIN_EFFECTIVE_RADIATION) {
                            sum += contributed;
                        }
                    }
                    return sum;
                }

                @Override
                public Double contact(HazardType type, HazardSource.Transmission.Contact t) {
                    AABB bounds = player.getBoundingBox();
                    Map<Player, Double> sourcePlayers = new HashMap<>();
                    for (Player candidate : level.players()) {
                        if (candidate.isRemoved()) {
                            continue;
                        }
                        if (!candidate.getBoundingBox().intersects(bounds)) {
                            continue;
                        }
                        double stackMultiplier = getItemAssociationStackMultiplier(candidate, a);
                        if (stackMultiplier > 0.0) {
                            sourcePlayers.put(candidate, stackMultiplier);
                        }
                    }
                    if (sourcePlayers.isEmpty()) {
                        return 0.0;
                    }
                    double sum = 0.0;
                    for (Map.Entry<Player, Double> entry : sourcePlayers.entrySet()) {
                        Player sourcePlayer = entry.getKey();
                        if (player.getBoundingBox().intersects(sourcePlayer.getBoundingBox())) {
                            sum += t.baseIntensity() * entry.getValue();
                        }
                    }
                    return Math.max(0.0, sum);
                }
            });
        }

        private double getItemAssociationStackMultiplier(Player candidate, HazardSource.Association.Item association) {
            double multiplier = 0.0;
            for (ItemStack stack : candidate.getInventory().items) {
                multiplier += getMatchingStackMultiplier(stack, association.stacks());
            }
            for (ItemStack stack : candidate.getInventory().offhand) {
                multiplier += getMatchingStackMultiplier(stack, association.stacks());
            }
            for (ItemStack stack : candidate.getInventory().armor) {
                multiplier += getMatchingStackMultiplier(stack, association.stacks());
            }
            return multiplier;
        }

        @Override
        public Double biome(HazardType type, HazardSource.Association.Biome a) {
            Level level = player.level();
            if (!a.biome().test(level.getBiome(player.blockPosition()))) {
                return 0.0;
            }
            return transmission.accept(type, new HazardSource.Transmission.Visitor<>() {
                @Override
                public Double sky(HazardType type, HazardSource.Transmission.Sky t) {
                    return computeSkyIntensity(type, t, level, player.blockPosition());
                }
            });
        }

        @Override
        public Double city(HazardType type, HazardSource.Association.City a) {
            Level level = player.level();
            if (!LostCityCompat.hasLostCities()) {
                return 0.0;
            }
            BlockPos pos = player.blockPosition();
            if (transmission instanceof HazardSource.Transmission.Point t) {
                if (a.buildings().isEmpty() && a.multibuildings().isEmpty()) {
                    return 0.0;
                }
                int maxDistance = t.maxDistance();
                if (maxDistance <= 0) {
                    return 0.0;
                }
                double sourceY = targetBodyY;
                double sum = 0.0;
                BlockPos.MutableBlockPos sourcePos = new BlockPos.MutableBlockPos();
                for (LostCityCompat.CitySource source : LostCityCompat.findCitySources(level, pos, a.style(), a.buildings(), a.multibuildings(), maxDistance)) {
                    sourcePos.set(Mth.floor(source.centerX()), Mth.floor(sourceY), Mth.floor(source.centerZ()));
                    if (!isChunkLoaded(level, sourcePos)) {
                        continue;
                    }
                    double dx = targetX - source.centerX();
                    double dz = targetZ - source.centerZ();
                    double d = Math.sqrt(dx * dx + dz * dz);
                    double raw = computePointRaw(t, d);
                    if (raw <= 0.0) {
                        continue;
                    }
                    double contributed = applyPointBlocking(type, level, t, source.centerX(), sourceY, source.centerZ(), raw);
                    if (contributed > MIN_EFFECTIVE_RADIATION) {
                        sum += contributed;
                    }
                }
                return sum;
            }
            boolean useBuildingCenter = !(falloff instanceof HazardSource.Falloff.None);
            LostCityCompat.CityArea cityArea = LostCityCompat.getCityArea(level, pos, a.style());
            if (cityArea == null && !useBuildingCenter) {
                return 0.0;
            }
            return transmission.accept(type, new HazardSource.Transmission.Visitor<>() {
                private List<LostCityCompat.CitySource> getCitySources() {
                    int searchRadius = cityArea != null ? cityArea.searchRadiusBlocks() : OUTSIDE_CITY_SOURCE_SEARCH_RADIUS;
                    return LostCityCompat.findCitySources(level, pos, a.style(), a.buildings(), a.multibuildings(), searchRadius);
                }

                @Override
                public Double sky(HazardType type, HazardSource.Transmission.Sky t) {
                    double intensity = computeSkyIntensity(type, t, level, pos);
                    if (!useBuildingCenter) {
                        if (!LostCityCompat.isCity(level, pos, a.style(), a.buildings(), a.multibuildings())) {
                            return 0.0;
                        }
                        return intensity;
                    }
                    if (a.buildings().isEmpty() && a.multibuildings().isEmpty()) {
                        return intensity;
                    }
                    double sum = 0.0;
                    for (LostCityCompat.CitySource source : getCitySources()) {
                        double dx = targetX - source.centerX();
                        double dz = targetZ - source.centerZ();
                        double d = Math.sqrt(dx * dx + dz * dz);
                        double contributed = applyFalloff(intensity, d, source.falloffRange(), falloff);
                        if (contributed > MIN_EFFECTIVE_RADIATION) {
                            sum += contributed;
                        }
                    }
                    return sum;
                }

            });
        }

        @Override
        public Double block(HazardType type, HazardSource.Association.Block a) {
            Level level = player.level();
            BlockPos center = player.blockPosition();
            boolean isTag = a.isTag();
            TagKey<Block> tag = isTag ? TagKey.create(Registries.BLOCK, a.blockOrTag()) : null;
            Block block = null;
            if (!isTag) {
                if (!BuiltInRegistries.BLOCK.containsKey(a.blockOrTag())) {
                    return 0.0;
                }
                block = BuiltInRegistries.BLOCK.get(a.blockOrTag());
            }
            Block finalBlock = block;
            TagKey<Block> finalTag = tag;

            return transmission.accept(type, new HazardSource.Transmission.Visitor<>() {
                private boolean matches(BlockState state) {
                    return isTag ? state.is(finalTag) : state.is(finalBlock);
                }

                @Override
                public Double point(HazardType type, HazardSource.Transmission.Point t) {
                    double maxDistance = t.maxDistance();
                    if (maxDistance <= 0) {
                        return 0.0;
                    }
                    int radius = (int) Math.ceil(maxDistance);
                    double maxDistanceSq = maxDistance * maxDistance;
                    double sum = 0.0;
                    BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
                    for (int dx = -radius; dx <= radius; dx++) {
                        for (int dy = -radius; dy <= radius; dy++) {
                            for (int dz = -radius; dz <= radius; dz++) {
                                double distSq = dx * dx + dy * dy + dz * dz;
                                if (distSq > maxDistanceSq) {
                                    continue;
                                }
                                mutable.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                                if (!isChunkLoaded(level, mutable)) {
                                    continue;
                                }
                                BlockState state = level.getBlockState(mutable);
                                if (!matches(state)) {
                                    continue;
                                }
                                double x = mutable.getX() + 0.5;
                                double y = mutable.getY() + 0.5;
                                double z = mutable.getZ() + 0.5;
                                double ddx = targetX - x;
                                double ddy = targetBodyY - y;
                                double ddz = targetZ - z;
                                double d = Math.sqrt(ddx * ddx + ddy * ddy + ddz * ddz);
                                double raw = computePointRaw(t, d);
                                if (raw <= 0.0) {
                                    continue;
                                }
                                double contributed = applyPointBlocking(type, level, t, x, y, z, raw, mutable.immutable());
                                if (contributed > MIN_EFFECTIVE_RADIATION) {
                                    sum += contributed;
                                }
                            }
                        }
                    }
                    return sum;
                }

                @Override
                public Double contact(HazardType type, HazardSource.Transmission.Contact t) {
                    AABB bounds = player.getBoundingBox();
                    int minX = (int) Math.floor(bounds.minX);
                    int minY = (int) Math.floor(bounds.minY);
                    int minZ = (int) Math.floor(bounds.minZ);
                    int maxX = (int) Math.floor(bounds.maxX);
                    int maxY = (int) Math.floor(bounds.maxY);
                    int maxZ = (int) Math.floor(bounds.maxZ);
                    for (BlockPos pos : BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ)) {
                        if (!isChunkLoaded(level, pos)) {
                            continue;
                        }
                        if (matches(level.getBlockState(pos))) {
                            return Math.max(0.0, t.baseIntensity());
                        }
                    }
                    return 0.0;
                }
            });
        }
    }

    private static double getMatchingStackMultiplier(ItemStack stack, List<ItemStackPredicate> predicates) {
        double multiplier = 0.0;
        for (ItemStackPredicate predicate : predicates) {
            multiplier = Math.max(multiplier, getMatchingStackMultiplier(stack, predicate));
        }
        return multiplier;
    }

    private static double getMatchingStackMultiplier(ItemStack stack, ItemStackPredicate predicate) {
        if (!predicate.matches(stack)) {
            return 0.0;
        }
        return (double) stack.getCount() / predicate.count();
    }

    private static class AbsorptionModel {
        private final double defaultAbsorption;
        private final Map<Block, Double> blockAbsorptions = new HashMap<>();
        private final List<TagRule> tagRules = new ArrayList<>();
        private final Int2DoubleOpenHashMap blockIdCache = new Int2DoubleOpenHashMap();

        private AbsorptionModel(HazardType.Blocking.Absorption absorption) {
            this.defaultAbsorption = clampAbsorption(absorption.defaultAbsorption());
            for (HazardType.Blocking.Absorption.BlockEntry entry : absorption.blocks()) {
                if (!BuiltInRegistries.BLOCK.containsKey(entry.block())) {
                    continue;
                }
                Block block = BuiltInRegistries.BLOCK.get(entry.block());
                blockAbsorptions.put(block, clampAbsorption(entry.absorption()));
            }
            for (HazardType.Blocking.Absorption.TagEntry entry : absorption.tags()) {
                tagRules.add(new TagRule(TagKey.create(Registries.BLOCK, entry.tag()), clampAbsorption(entry.absorption())));
            }
            blockIdCache.defaultReturnValue(Double.NaN);
        }

        private double getAbsorption(BlockState state) {
            if (state.isAir()) {
                return 0.0;
            }
            Block block = state.getBlock();
            int id = BuiltInRegistries.BLOCK.getId(block);
            double cached = blockIdCache.get(id);
            if (!Double.isNaN(cached)) {
                return cached;
            }

            Double configured = blockAbsorptions.get(block);
            double value = configured == null ? defaultAbsorption : configured;
            if (configured == null && !tagRules.isEmpty()) {
                for (TagRule rule : tagRules) {
                    if (state.is(rule.tag())) {
                        value = Math.max(value, rule.absorption());
                        if (value >= 1.0) {
                            value = 1.0;
                            break;
                        }
                    }
                }
            }
            value = clampAbsorption(value);
            blockIdCache.put(id, value);
            return value;
        }

        private double verticalFactor(Level level, int x, int z, int startY, int endY, double cutoffFactor) {
            if (startY <= endY) {
                return 1.0;
            }
            if (cutoffFactor >= 1.0) {
                return 0.0;
            }
            BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
            double factor = 1.0;
            for (int y = startY; y > endY; y--) {
                mutable.set(x, y, z);
                if (!isChunkLoaded(level, mutable)) {
                    return 0.0;
                }
                double absorption = getAbsorption(level.getBlockState(mutable));
                if (absorption <= 0.0) {
                    continue;
                }
                factor *= (1.0 - absorption);
                if (factor <= cutoffFactor) {
                    return 0.0;
                }
            }
            return factor;
        }

        private double lineFactor(Level level, double sx, double sy, double sz, double ex, double ey, double ez, double cutoffFactor) {
            if (cutoffFactor >= 1.0) {
                return 0.0;
            }
            int x = Mth.floor(sx);
            int y = Mth.floor(sy);
            int z = Mth.floor(sz);
            int endX = Mth.floor(ex);
            int endY = Mth.floor(ey);
            int endZ = Mth.floor(ez);

            if (x == endX && y == endY && z == endZ) {
                return 1.0;
            }

            double dx = ex - sx;
            double dy = ey - sy;
            double dz = ez - sz;

            int stepX = dx > 0 ? 1 : (dx < 0 ? -1 : 0);
            int stepY = dy > 0 ? 1 : (dy < 0 ? -1 : 0);
            int stepZ = dz > 0 ? 1 : (dz < 0 ? -1 : 0);

            double tDeltaX = stepX == 0 ? Double.POSITIVE_INFINITY : 1.0 / Math.abs(dx);
            double tDeltaY = stepY == 0 ? Double.POSITIVE_INFINITY : 1.0 / Math.abs(dy);
            double tDeltaZ = stepZ == 0 ? Double.POSITIVE_INFINITY : 1.0 / Math.abs(dz);

            double tMaxX = stepX == 0 ? Double.POSITIVE_INFINITY
                    : (stepX > 0 ? (x + 1.0 - sx) : (sx - x)) * tDeltaX;
            double tMaxY = stepY == 0 ? Double.POSITIVE_INFINITY
                    : (stepY > 0 ? (y + 1.0 - sy) : (sy - y)) * tDeltaY;
            double tMaxZ = stepZ == 0 ? Double.POSITIVE_INFINITY
                    : (stepZ > 0 ? (z + 1.0 - sz) : (sz - z)) * tDeltaZ;

            double factor = 1.0;
            int maxSteps = 1 + Math.abs(endX - x) + Math.abs(endY - y) + Math.abs(endZ - z);
            BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
            boolean processCurrent = false;

            for (int i = 0; i <= maxSteps; i++) {
                if (processCurrent && !(x == endX && y == endY && z == endZ)) {
                    mutable.set(x, y, z);
                    if (!isChunkLoaded(level, mutable)) {
                        return 0.0;
                    }
                    double absorption = getAbsorption(level.getBlockState(mutable));
                    if (absorption > 0.0) {
                        factor *= (1.0 - absorption);
                        if (factor <= cutoffFactor) {
                            return 0.0;
                        }
                    }
                }
                if (x == endX && y == endY && z == endZ) {
                    break;
                }
                processCurrent = true;
                if (tMaxX <= tMaxY && tMaxX <= tMaxZ) {
                    x += stepX;
                    tMaxX += tDeltaX;
                } else if (tMaxY <= tMaxZ) {
                    y += stepY;
                    tMaxY += tDeltaY;
                } else {
                    z += stepZ;
                    tMaxZ += tDeltaZ;
                }
            }

            return factor;
        }
    }

    private record TagRule(TagKey<Block> tag, double absorption) {
    }
}
