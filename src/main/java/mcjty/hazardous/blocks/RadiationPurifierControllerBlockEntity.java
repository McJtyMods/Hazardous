package mcjty.hazardous.blocks;

import mcjty.hazardous.setup.Config;
import mcjty.lib.api.container.DefaultContainerProvider;
import mcjty.lib.container.GenericContainer;
import mcjty.lib.tileentity.GenericEnergyStorage;
import mcjty.lib.tileentity.TickingTileEntity;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.Lazy;

import static mcjty.hazardous.setup.Registration.HAZARD_IMMUNITY;
import static mcjty.hazardous.setup.Registration.RADIATION_PURIFIER_CONTROLLER;
import static mcjty.hazardous.setup.Registration.RADIATION_PURIFIER_CONTROLLER_BLOCK_ENTITY;
import static mcjty.hazardous.setup.Registration.RADIATION_PURIFIER_MENU;
import static mcjty.lib.api.container.DefaultContainerProvider.empty;
import static mcjty.lib.setup.Registration.ITEM_ENERGY;

public class RadiationPurifierControllerBlockEntity extends TickingTileEntity {

    private final GenericEnergyStorage energyStorage = new GenericEnergyStorage(this, true,
            Config.RADIATION_PURIFIER_MAX_ENERGY.get(), Config.RADIATION_PURIFIER_MAX_ENERGY.get());

    private final Lazy<MenuProvider> screenHandler = Lazy.of(() -> new DefaultContainerProvider<GenericContainer>("Radiation Purifier")
            .containerSupplier(empty(RADIATION_PURIFIER_MENU, this))
            .energyHandler(() -> energyStorage)
            .setupSync(this));

    public RadiationPurifierControllerBlockEntity(BlockPos pos, BlockState state) {
        super(RADIATION_PURIFIER_CONTROLLER_BLOCK_ENTITY.get(), pos, state);
    }

    public MenuProvider getScreenHandler() {
        return screenHandler.get();
    }

    public GenericEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    @Override
    protected void saveAdditional(ValueOutput tag) {
        super.saveAdditional(tag);
        tag.putLong("Energy", energyStorage.getEnergy());
    }

    @Override
    protected void loadAdditional(ValueInput tag) {
        super.loadAdditional(tag);
        energyStorage.setEnergy(tag.getLongOr("Energy", 0L));
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter input) {
        super.applyImplicitComponents(input);
        energyStorage.applyImplicitComponents(input.get(ITEM_ENERGY.get()));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        energyStorage.collectImplicitComponents(builder);
    }

    @Override
    protected void tickServer() {
        if (level == null) {
            return;
        }

        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 20L) == 0L) {
            RadiationPurifierControllerBlock.updateFormation(level, worldPosition);
        }

        BlockState state = level.getBlockState(worldPosition);
        if (!state.is(RADIATION_PURIFIER_CONTROLLER.get())) {
            return;
        }

        boolean formed = state.getValue(RadiationPurifierControllerBlock.FORMED);
        long energyPerTick = Config.RADIATION_PURIFIER_ENERGY_PER_TICK.get();
        boolean active = formed && energyStorage.getEnergy() >= energyPerTick;
        if (active && energyPerTick > 0) {
            energyStorage.consumeEnergy(energyPerTick);
        }
        setActive(state, active);

        if (active) {
            int interval = Config.RADIATION_PURIFIER_PLAYER_SCAN_INTERVAL.get();
            if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), (long) interval) == 0L) {
                grantImmunity(state, interval);
            }
        }
    }

    private void setActive(BlockState state, boolean active) {
        if (state.getValue(RadiationPurifierControllerBlock.ACTIVE) != active) {
            level.setBlock(worldPosition, state.setValue(RadiationPurifierControllerBlock.ACTIVE, active), Block.UPDATE_ALL);
        }
    }

    private void grantImmunity(BlockState state, int interval) {
        int radius = Config.RADIATION_PURIFIER_RADIUS.get();
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        Vec3 center = Vec3.atCenterOf(worldPosition).relative(facing.getOpposite(), 0.5);
        AABB searchBox = new AABB(center, center).inflate(radius);
        double radiusSquared = (double) radius * radius;
        // Keep the effect above Minecraft's ten-second HUD warning range between scans so its icon does not flash.
        int effectDuration = Math.max(240, interval + 220);

        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, searchBox,
                player -> player.distanceToSqr(center) <= radiusSquared)) {
            player.addEffect(new MobEffectInstance(HAZARD_IMMUNITY, effectDuration,
                    0, false, false, true));
        }
    }
}
