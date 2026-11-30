package io.github.gwsheridan.afterlaw.game;

import io.github.gwsheridan.afterlaw.foundation.AssayOdds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.DropperBlockEntity;

public final class ProbabilityPress {
    private static final TagKey<Block> BEDS = FoundationEnvironment.blockTag("probability_beds");
    private static final TagKey<Block> AMPLIFIERS = FoundationEnvironment.blockTag("probability_amplifiers");
    private static final ResourceLocation SEQUENCE = Afterlaw.id("probability_press");

    private ProbabilityPress() {}

    public static boolean tryHandlePulse(ServerLevel level, BlockPos position, DropperBlockEntity press) {
        BlockPos bed = position.below();
        if (!FoundationEnvironment.matches(level, bed, BEDS)) {
            return false;
        }
        level.levelEvent(assay(level, bed, press) ? 1000 : 1001, position, 0);
        return true;
    }

    private static boolean assay(ServerLevel level, BlockPos bed, DropperBlockEntity press) {
        var inventory = new PressInventory(press);
        // Reserve space for either result so a full inventory cannot selectively discard rolls.
        if (!inventory.take(Items.GRAVEL, 1) || !inventory.take(Items.REDSTONE, 1)
            || !inventory.canStore(Items.FLINT) || !inventory.canStore(Items.SAND)) {
            return false;
        }
        boolean amplified = false;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (FoundationEnvironment.matches(level, bed.relative(direction), AMPLIFIERS)) {
                amplified = true;
                break;
            }
        }
        int roll = level.getRandomSequence(SEQUENCE).nextInt(AssayOdds.OUTCOMES);
        inventory.store(AssayOdds.yieldsFlint(roll, amplified) ? Items.FLINT : Items.SAND);
        inventory.commit();
        return true;
    }
}
