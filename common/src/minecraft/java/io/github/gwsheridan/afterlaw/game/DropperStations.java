package io.github.gwsheridan.afterlaw.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DropperBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class DropperStations {
    private DropperStations() {}

    public static boolean tryHandlePulse(ServerLevel level, BlockPos position, BlockState state) {
        Outcome outcome = operate(level, position, state);
        if (outcome == Outcome.APPLIED) {
            CausalLinks.follow(level, position);
        }
        return outcome != Outcome.UNHANDLED;
    }

    static Outcome operate(ServerLevel level, BlockPos position, BlockState state) {
        if (!(state.getBlock() instanceof DropperBlock)) {
            return Outcome.UNHANDLED;
        }
        Direction facing = state.getValue(DispenserBlock.FACING);
        if (facing == Direction.UP) {
            return Outcome.UNHANDLED;
        }
        var press = level.getBlockEntity(position, BlockEntityType.DROPPER).orElse(null);
        if (press == null) {
            return Outcome.UNHANDLED;
        }

        Outcome outcome;
        if (facing == Direction.DOWN) {
            outcome = MatterPress.operate(level, position, press);
            if (outcome == Outcome.UNHANDLED) {
                outcome = ProbabilityPress.operate(level, position, press);
            }
        } else {
            outcome = EntropyStation.operate(level, position, facing, press);
        }
        if (outcome != Outcome.UNHANDLED) {
            level.levelEvent(outcome == Outcome.APPLIED ? 1000 : 1001, position, 0);
        }
        return outcome;
    }
}
