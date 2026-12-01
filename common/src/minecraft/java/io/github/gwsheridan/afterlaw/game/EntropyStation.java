package io.github.gwsheridan.afterlaw.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.Optional;

public final class EntropyStation {
    private static final TagKey<Block> BEDS = FoundationEnvironment.blockTag("entropy_beds");

    private EntropyStation() {}

    public static boolean tryHandlePulse(ServerLevel level, BlockPos position, Direction facing, DropperBlockEntity station) {
        if (!FoundationEnvironment.matches(level, position.below(), BEDS)) {
            return false;
        }
        boolean applied = treatCopper(level, position.relative(facing), station);
        level.levelEvent(applied ? 1000 : 1001, position, 0);
        return true;
    }

    private static boolean treatCopper(ServerLevel level, BlockPos target, DropperBlockEntity station) {
        var chunk = FoundationEnvironment.loadedChunk(level, target);
        if (chunk == null) {
            return false;
        }
        var state = chunk.getBlockState(target);
        if (!(state.getBlock() instanceof WeatheringCopper copper)) {
            return false;
        }

        var inventory = new PressInventory(station);
        Treatment selected = null;
        for (Treatment treatment : Treatment.values()) {
            if (inventory.take(treatment.reagent, 1)) {
                // Reject a mixed load without committing any reagent removals.
                if (selected != null) {
                    return false;
                }
                selected = treatment;
            }
        }
        if (selected == null) {
            return false;
        }
        var result = selected.apply(state, copper).orElse(null);
        if (result == null || result.is(state.getBlock()) || !level.setBlockAndUpdate(target, result)) {
            return false;
        }
        inventory.commit();
        level.gameEvent(GameEvent.BLOCK_CHANGE, target, GameEvent.Context.of(level.getBlockState(target)));
        return true;
    }

    private enum Treatment {
        AGE(Items.ROTTEN_FLESH),
        RESTORE(Items.AMETHYST_SHARD),
        PRESERVE(Items.HONEYCOMB);

        private final Item reagent;

        Treatment(Item reagent) {
            this.reagent = reagent;
        }

        Optional<BlockState> apply(BlockState state, WeatheringCopper copper) {
            return switch (this) {
                case AGE -> copper.getNext(state);
                case RESTORE -> WeatheringCopper.getPrevious(state);
                case PRESERVE -> HoneycombItem.getWaxed(state);
            };
        }
    }
}
