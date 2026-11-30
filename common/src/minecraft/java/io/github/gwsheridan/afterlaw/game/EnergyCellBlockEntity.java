package io.github.gwsheridan.afterlaw.game;

import io.github.gwsheridan.afterlaw.foundation.EnergyStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

public final class EnergyCellBlockEntity extends BlockEntity {
    private static final int INTERVAL = 20;
    private static final int MAX_CONDUCTORS = 4;
    private static final TagKey<Block> CONDUCTORS = FoundationEnvironment.blockTag("energy_conductors");

    private final EnergyStorage storage = new EnergyStorage();

    public EnergyCellBlockEntity(BlockPos position, BlockState state) {
        super(EnergyCellBlock.entityType(), position, state);
    }

    public int charge() {
        return storage.charge();
    }

    public int comparatorSignal() {
        return storage.comparatorSignal();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        storage.restore(tag.getInt("Charge"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Charge", charge());
    }

    static void tick(Level level, BlockPos position, BlockState state, EnergyCellBlockEntity cell) {
        long tick = level.getGameTime();
        if (tick % INTERVAL != 0) {
            return;
        }

        int before = cell.charge();
        cell.storage.generate(daylightPower(level, position.above()));
        if (cell.charge() > 0) {
            var receiver = findReceiver(level, position, state.getValue(EnergyCellBlock.FACING));
            if (receiver != null && cell.storage.transferTo(receiver.storage, tick) > 0) {
                receiver.setChanged();
            }
        }
        if (before != cell.charge()) {
            cell.setChanged();
        }
    }

    private static int daylightPower(Level level, BlockPos detectorPosition) {
        BlockState detector = level.getBlockState(detectorPosition);
        if (detector.is(Blocks.DAYLIGHT_DETECTOR) && !detector.getValue(DaylightDetectorBlock.INVERTED)
            && level.dimensionType().hasSkyLight() && level.canSeeSky(detectorPosition.above())) {
            return detector.getValue(DaylightDetectorBlock.POWER);
        }
        return 0;
    }

    private static EnergyCellBlockEntity findReceiver(Level level, BlockPos start, Direction output) {
        var position = start.mutable();
        for (int distance = 1; distance <= MAX_CONDUCTORS + 1; distance++) {
            position.move(output);
            LevelChunk chunk = FoundationEnvironment.loadedChunk(level, position);
            if (chunk == null) {
                return null;
            }
            BlockState state = chunk.getBlockState(position);
            if (state.is(CONDUCTORS)) {
                continue;
            }
            if (state.getBlock() instanceof EnergyCellBlock && state.getValue(EnergyCellBlock.FACING) == output
                && chunk.getBlockEntity(position, LevelChunk.EntityCreationType.CHECK) instanceof EnergyCellBlockEntity receiver) {
                return receiver;
            }
            return null;
        }
        return null;
    }
}
