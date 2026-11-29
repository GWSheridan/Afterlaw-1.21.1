package io.github.gwsheridan.afterlaw.game;

import io.github.gwsheridan.afterlaw.mixin.DispenserInventoryAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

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

    public static boolean tryHandlePulse(ServerLevel level, BlockState state, BlockPos position) {
        if (state.getValue(DispenserBlock.FACING) != Direction.DOWN
            || !FoundationEnvironment.matches(level, position.below(), BEDS)) {
            return false;
        }
        var press = level.getBlockEntity(position, BlockEntityType.DROPPER).orElse(null);
        if (press == null) {
            return false;
        }
        level.levelEvent(runRecipe(press) ? 1000 : 1001, position, 0);
        return true;
    }

    private static boolean runRecipe(DropperBlockEntity press) {
        int slots = press.getContainerSize();
        for (Recipe recipe : RECIPES) {
            var revised = NonNullList.withSize(slots, ItemStack.EMPTY);
            for (int slot = 0; slot < slots; slot++) {
                revised.set(slot, press.getItem(slot).copy());
            }
            if (!consume(revised, recipe.inputs())) {
                continue;
            }
            if (!insert(revised, recipe.output().get().getDefaultInstance(), press.getMaxStackSize())) {
                return false;
            }

            // Publish the complete inventory before notifying menus, hoppers or comparators.
            ((DispenserInventoryAccess) press).afterlaw$replaceItems(revised);
            press.setChanged();
            return true;
        }
        return false;
    }

    private static boolean consume(List<ItemStack> stacks, List<Ingredient> ingredients) {
        for (Ingredient ingredient : ingredients) {
            ItemStack sample = ingredient.item().getDefaultInstance();
            int remaining = ingredient.count();
            for (ItemStack stack : stacks) {
                if (ItemStack.isSameItemSameComponents(stack, sample)) {
                    int taken = Math.min(remaining, stack.getCount());
                    stack.shrink(taken);
                    remaining -= taken;
                    if (remaining == 0) {
                        break;
                    }
                }
            }
            if (remaining != 0) {
                return false;
            }
        }
        return true;
    }

    private static boolean insert(List<ItemStack> stacks, ItemStack output, int limit) {
        int empty = -1;
        for (int slot = 0; slot < stacks.size(); slot++) {
            ItemStack stack = stacks.get(slot);
            if (stack.isEmpty() && empty == -1) {
                empty = slot;
            } else if (ItemStack.isSameItemSameComponents(stack, output)
                && stack.getCount() < Math.min(limit, output.getMaxStackSize())) {
                stack.grow(1);
                return true;
            }
        }
        if (empty == -1) {
            return false;
        }
        stacks.set(empty, output);
        return true;
    }

    private record Ingredient(Item item, int count) {}

    private record Recipe(List<Ingredient> inputs, Supplier<Item> output) {}
}
