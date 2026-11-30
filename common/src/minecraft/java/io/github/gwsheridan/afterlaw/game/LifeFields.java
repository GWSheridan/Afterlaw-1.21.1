package io.github.gwsheridan.afterlaw.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

public final class LifeFields {
    private static final int INTERVAL = 40;
    private static final int ANIMAL_RANGE = 3;
    private static final int THAW_TICKS = 40;
    private static final TagKey<Block> BEDS = FoundationEnvironment.blockTag("life_beds");
    private static final TagKey<Block> CROPS = FoundationEnvironment.blockTag("life_crops");
    private static final TagKey<EntityType<?>> ANIMALS = TagKey.create(Registries.ENTITY_TYPE, Afterlaw.id("life_animals"));

    private LifeFields() {}

    public static void tick(Level level, BlockPos position, BlockState hive) {
        if (Math.floorMod(level.getGameTime() + position.hashCode(), INTERVAL) != 0
            || !(hive.is(Blocks.BEEHIVE) || hive.is(Blocks.BEE_NEST))) {
            return;
        }
        int honey = hive.getValue(BeehiveBlock.HONEY_LEVEL);
        if (honey == 0 || !FoundationEnvironment.matches(level, position.below(), BEDS)) {
            return;
        }
        if (tendAnimal(level, position) || advanceCrop(level, position)) {
            // An event listener can replace a hive while an effect is resolving.
            if (level.getBlockState(position) == hive) {
                level.setBlockAndUpdate(position, hive.setValue(BeehiveBlock.HONEY_LEVEL, honey - 1));
            }
        }
    }

    private static boolean tendAnimal(Level level, BlockPos position) {
        Vec3 center = Vec3.atCenterOf(position);
        var candidate = level.getEntitiesOfClass(Animal.class, new AABB(position).inflate(ANIMAL_RANGE),
                animal -> animal.isAlive() && animal.getType().is(ANIMALS)
                    && (animal.getTicksFrozen() > 0 || animal.getHealth() < animal.getMaxHealth())
                    && animal.distanceToSqr(center) <= ANIMAL_RANGE * ANIMAL_RANGE)
            .stream()
            .min(Comparator.comparing((Animal animal) -> animal.getTicksFrozen() == 0)
                .thenComparingDouble(animal -> animal.distanceToSqr(center)))
            .orElse(null);
        if (candidate == null) {
            return false;
        }
        if (candidate.getTicksFrozen() > 0) {
            candidate.setTicksFrozen(Math.max(0, candidate.getTicksFrozen() - THAW_TICKS));
            return true;
        }
        float health = candidate.getHealth();
        candidate.heal(1.0F);
        return candidate.getHealth() > health;
    }

    private static boolean advanceCrop(Level level, BlockPos hive) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos position = hive.relative(direction);
            var chunk = FoundationEnvironment.loadedChunk(level, position);
            if (chunk == null) {
                continue;
            }
            var state = chunk.getBlockState(position);
            if (!state.is(CROPS) || !(state.getBlock() instanceof CropBlock crop) || crop.isMaxAge(state)) {
                continue;
            }
            var soil = chunk.getBlockState(position.below());
            if (soil.is(Blocks.FARMLAND) && soil.getValue(FarmBlock.MOISTURE) > 0
                && level.getRawBrightness(position, 0) >= 9 && state.canSurvive(level, position)
                && level.setBlock(position, crop.getStateForAge(crop.getAge(state) + 1), Block.UPDATE_CLIENTS)) {
                return true;
            }
        }
        return false;
    }
}
