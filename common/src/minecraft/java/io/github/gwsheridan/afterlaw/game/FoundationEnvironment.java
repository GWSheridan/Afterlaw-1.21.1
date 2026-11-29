package io.github.gwsheridan.afterlaw.game;

import io.github.gwsheridan.afterlaw.api.ProbeCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.EnumSet;
import java.util.Set;

final class FoundationEnvironment {
    private static final TagKey<Block> COUPLERS = blockTag("gravity_couplers");
    private static final TagKey<Block> SHIELDS = blockTag("gravity_shields");
    private static final TagKey<Block> POWER_SOURCES = blockTag("gravity_power_sources");

    private FoundationEnvironment() {}

    static Set<ProbeCondition> sample(ServerPlayer player) {
        var conditions = EnumSet.noneOf(ProbeCondition.class);
        if (!player.onGround()) {
            return conditions;
        }
        var level = player.serverLevel();
        BlockPos platform = player.getOnPos();
        if (!matches(level, platform, COUPLERS)) {
            return conditions;
        }
        conditions.add(ProbeCondition.COUPLED);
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

    private static boolean matches(ServerLevel level, BlockPos position, TagKey<Block> material) {
        var chunk = level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(position.getX()),
            SectionPos.blockToSectionCoord(position.getZ()));
        return chunk != null && chunk.getBlockState(position).is(material);
    }

    private static TagKey<Block> blockTag(String path) {
        return TagKey.create(Registries.BLOCK, Afterlaw.id(path));
    }
}
