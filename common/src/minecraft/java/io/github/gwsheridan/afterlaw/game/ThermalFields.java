package io.github.gwsheridan.afterlaw.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public final class ThermalFields {
    private static final int INTERVAL = 20;
    private static final int MAX_CONDUCTORS = 4;
    private static final TagKey<Block> CONDUCTORS = FoundationEnvironment.blockTag("thermal_conductors");
    private static final TagKey<Block> HEATER_BASES = FoundationEnvironment.blockTag("thermal_heater_bases");
    private static final TagKey<Block> COOLER_BASES = FoundationEnvironment.blockTag("thermal_cooler_bases");

    private ThermalFields() {}

    public static boolean isCampfire(BlockState state) {
        return state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE);
    }

    public static <T extends BlockEntity> BlockEntityTicker<T> wrap(BlockEntityTicker<T> vanilla) {
        return (level, position, state, campfire) -> {
            vanilla.tick(level, position, state, campfire);
            // Stagger the periodic checks across nearby campfires.
            if (Math.floorMod(level.getGameTime() + position.hashCode(), INTERVAL) == 0 && !campfire.isRemoved()) {
                transfer(level, position, campfire.getBlockState());
            }
        };
    }

    private static void transfer(Level level, BlockPos position, BlockState state) {
        Transfer source = sourceAt(level, position, state);
        if (source == null) {
            return;
        }

        for (Direction side : Direction.Plane.HORIZONTAL) {
            Terminal basin = followConductors(level, position, side);
            if (basin == null || !basin.state().is(source.input)
                || hasOpposingSource(level, basin.position(), side.getOpposite(), source)) {
                continue;
            }
            BlockState result = source.output.defaultBlockState()
                .setValue(LayeredCauldronBlock.LEVEL, basin.state().getValue(LayeredCauldronBlock.LEVEL));
            if (level.setBlockAndUpdate(basin.position(), result)) {
                level.gameEvent(GameEvent.BLOCK_CHANGE, basin.position(), GameEvent.Context.of(result));
            }
        }
    }

    private static boolean hasOpposingSource(Level level, BlockPos basin, Direction incoming, Transfer source) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (side == incoming) {
                continue;
            }
            Terminal candidate = followConductors(level, basin, side);
            if (candidate != null && sourceAt(level, candidate.position(), candidate.state()) == source.opposite()) {
                return true;
            }
        }
        return false;
    }

    private static Terminal followConductors(Level level, BlockPos start, Direction side) {
        var position = start.mutable();
        for (int distance = 1; distance <= MAX_CONDUCTORS + 1; distance++) {
            position.move(side);
            var chunk = FoundationEnvironment.loadedChunk(level, position);
            if (chunk == null) {
                return null;
            }
            BlockState state = chunk.getBlockState(position);
            if (!state.is(CONDUCTORS)) {
                return new Terminal(position.immutable(), state);
            }
        }
        return null;
    }

    private static Transfer sourceAt(Level level, BlockPos position, BlockState state) {
        if (!isCampfire(state) || state.getValue(CampfireBlock.WATERLOGGED)) {
            return null;
        }
        boolean lit = state.getValue(CampfireBlock.LIT);
        if (!FoundationEnvironment.matches(level, position.below(), lit ? HEATER_BASES : COOLER_BASES)) {
            return null;
        }
        return lit ? Transfer.HEAT : Transfer.COOL;
    }

    private record Terminal(BlockPos position, BlockState state) {}

    private enum Transfer {
        HEAT(Blocks.POWDER_SNOW_CAULDRON, Blocks.WATER_CAULDRON),
        COOL(Blocks.WATER_CAULDRON, Blocks.POWDER_SNOW_CAULDRON);

        private final Block input;
        private final Block output;

        Transfer(Block input, Block output) {
            this.input = input;
            this.output = output;
        }

        Transfer opposite() {
            return this == HEAT ? COOL : HEAT;
        }
    }
}
