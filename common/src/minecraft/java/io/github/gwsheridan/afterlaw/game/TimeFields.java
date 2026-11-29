package io.github.gwsheridan.afterlaw.game;

import io.github.gwsheridan.afterlaw.foundation.ProcessRate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.chunk.LevelChunk;

public final class TimeFields {
    private static final TagKey<Block> PLATES = FoundationEnvironment.blockTag("time_plates");
    private static final TagKey<Block> ACCELERATORS = FoundationEnvironment.blockTag("time_accelerators");
    private static final TagKey<Block> RETARDERS = FoundationEnvironment.blockTag("time_retarders");

    private TimeFields() {}

    public static <T extends BlockEntity> BlockEntityTicker<T> wrap(BlockEntityTicker<T> vanilla) {
        return (level, position, state, machine) -> {
            int updates = rate(level, position).updates(level.getGameTime());
            if (updates == 0) {
                return;
            }
            vanilla.tick(level, position, state, machine);
            if (updates != 2 || machine.isRemoved()) {
                return;
            }

            // The first update may have changed the block state or replaced the machine.
            LevelChunk chunk = FoundationEnvironment.loadedChunk(level, position);
            if (chunk != null && chunk.getBlockEntity(position, LevelChunk.EntityCreationType.CHECK) == machine) {
                var current = chunk.getBlockState(position);
                if (current.is(state.getBlock())) {
                    vanilla.tick(level, position, current, machine);
                }
            }
        };
    }

    private static ProcessRate rate(Level level, BlockPos position) {
        BlockPos plate = position.below();
        if (!FoundationEnvironment.matches(level, plate, PLATES)) {
            return ProcessRate.NORMAL;
        }

        boolean accelerator = false;
        boolean retarder = false;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos adjacent = plate.relative(side);
            accelerator |= FoundationEnvironment.matches(level, adjacent, ACCELERATORS);
            retarder |= FoundationEnvironment.matches(level, adjacent, RETARDERS);
        }
        return ProcessRate.fromEmitters(accelerator, retarder);
    }
}
