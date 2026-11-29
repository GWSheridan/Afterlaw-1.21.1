package io.github.gwsheridan.afterlaw.game;

import io.github.gwsheridan.afterlaw.api.ProbeCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.EnumSet;
import java.util.Set;

final class FoundationEnvironment {
    private static final TagKey<Block> COUPLERS = blockTag("gravity_couplers");
    private static final TagKey<Block> SHIELDS = blockTag("gravity_shields");
    private static final TagKey<Block> POWER_SOURCES = blockTag("gravity_power_sources");

    private FoundationEnvironment() {}

    static Set<ProbeCondition> sample(ServerPlayer player) {
        return player.onGround() ? samplePlatform(player.serverLevel(), player.getOnPos()) : Set.of();
    }

    static Set<ProbeCondition> sampleColumn(Level level, BlockPos feet, int height) {
        LevelChunk chunk = loadedChunk(level, feet);
        if (chunk == null || !chunk.getBlockState(feet).isAir()) {
            return Set.of();
        }
        var position = feet.mutable();
        for (int distance = 1; distance <= height; distance++) {
            position.move(Direction.DOWN);
            var state = chunk.getBlockState(position);
            if (!state.isAir()) {
                return state.is(COUPLERS) ? sampleCoupler(level, position) : Set.of();
            }
        }
        return Set.of();
    }

    private static Set<ProbeCondition> samplePlatform(Level level, BlockPos platform) {
        return matches(level, platform, COUPLERS) ? sampleCoupler(level, platform) : Set.of();
    }

    private static Set<ProbeCondition> sampleCoupler(Level level, BlockPos platform) {
        var conditions = EnumSet.of(ProbeCondition.COUPLED);
        if (matches(level, platform.below(), SHIELDS)) {
            conditions.add(ProbeCondition.GROUNDED);
        }
        for (Direction face : Direction.values()) {
            if (matches(level, platform.relative(face), POWER_SOURCES)) {
                conditions.add(ProbeCondition.POWERED);
                break;
            }
        }
        return conditions;
    }

    private static boolean matches(Level level, BlockPos position, TagKey<Block> material) {
        var chunk = loadedChunk(level, position);
        return chunk != null && chunk.getBlockState(position).is(material);
    }

    private static LevelChunk loadedChunk(Level level, BlockPos position) {
        int x = SectionPos.blockToSectionCoord(position.getX());
        int z = SectionPos.blockToSectionCoord(position.getZ());
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.getChunkSource().getChunkNow(x, z);
        }
        return level.getChunkSource().getChunk(x, z, false);
    }

    private static TagKey<Block> blockTag(String path) {
        return TagKey.create(Registries.BLOCK, Afterlaw.id(path));
    }
}
