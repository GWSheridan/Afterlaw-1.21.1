package io.github.gwsheridan.afterlaw.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.DropperBlock;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

final class CausalLinks {
    private static final TagKey<Block> CONNECTORS = FoundationEnvironment.blockTag("causality_connectors");
    private static final int MAX_STATIONS = 8;

    private CausalLinks() {}

    static void follow(ServerLevel level, BlockPos origin) {
        var pending = new ArrayDeque<BlockPos>();
        var visited = new HashSet<BlockPos>();
        visited.add(origin);
        findNeighbors(level, origin, pending, visited);

        while (!pending.isEmpty()) {
            BlockPos position = pending.removeFirst();
            var chunk = FoundationEnvironment.loadedChunk(level, position);
            // Operate without calling the redstone entry point, so this pulse owns the whole queue.
            if (chunk != null && DropperStations.operate(level, position, chunk.getBlockState(position)) == Outcome.APPLIED) {
                findNeighbors(level, position, pending, visited);
            }
        }
    }

    private static void findNeighbors(ServerLevel level, BlockPos position, ArrayDeque<BlockPos> pending, Set<BlockPos> visited) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (visited.size() == MAX_STATIONS) {
                return;
            }
            BlockPos connector = position.relative(direction);
            if (!isEnabled(level, connector)) {
                continue;
            }
            BlockPos next = connector.relative(direction);
            var chunk = FoundationEnvironment.loadedChunk(level, next);
            if (chunk != null && chunk.getBlockState(next).getBlock() instanceof DropperBlock && visited.add(next)) {
                pending.addLast(next);
            }
        }
    }

    private static boolean isEnabled(ServerLevel level, BlockPos connector) {
        var chunk = FoundationEnvironment.loadedChunk(level, connector);
        if (chunk == null || !chunk.getBlockState(connector).is(CONNECTORS)) {
            return false;
        }
        var bulb = chunk.getBlockState(connector.below());
        return bulb.getBlock() instanceof CopperBulbBlock && bulb.getValue(CopperBulbBlock.LIT);
    }
}
