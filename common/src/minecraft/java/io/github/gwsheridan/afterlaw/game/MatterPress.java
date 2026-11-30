package io.github.gwsheridan.afterlaw.game;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.DropperBlockEntity;

import java.util.List;
import java.util.function.Supplier;

public final class MatterPress {
    private static final TagKey<Block> BEDS = FoundationEnvironment.blockTag("matter_press_beds");
    private static final List<Recipe> RECIPES = List.of(
        new Recipe(List.of(new Ingredient(Items.SAND, 1), new Ingredient(Items.CLAY_BALL, 4)), () -> Items.TERRACOTTA),
        new Recipe(List.of(new Ingredient(Items.COBBLESTONE, 9)), MatterBlock.COMPRESSED_COBBLESTONE::item),
        new Recipe(List.of(new Ingredient(Items.STONE_BRICKS, 1), new Ingredient(Items.IRON_INGOT, 1)),
            MatterBlock.REINFORCED_STONE_BRICKS::item)
    );

    private MatterPress() {}

    public static boolean tryHandlePulse(ServerLevel level, BlockPos position, DropperBlockEntity press) {
        if (!FoundationEnvironment.matches(level, position.below(), BEDS)) {
            return false;
        }
        level.levelEvent(runRecipe(press) ? 1000 : 1001, position, 0);
        return true;
    }

    private static boolean runRecipe(DropperBlockEntity press) {
        for (Recipe recipe : RECIPES) {
            var inventory = new PressInventory(press);
            if (!recipe.inputs().stream().allMatch(input -> inventory.take(input.item(), input.count()))) {
                continue;
            }
            if (!inventory.store(recipe.output().get())) {
                return false;
            }
            inventory.commit();
            return true;
        }
        return false;
    }

    private record Ingredient(Item item, int count) {}

    private record Recipe(List<Ingredient> inputs, Supplier<Item> output) {}
}
