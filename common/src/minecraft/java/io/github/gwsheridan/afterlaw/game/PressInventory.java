package io.github.gwsheridan.afterlaw.game;

import io.github.gwsheridan.afterlaw.mixin.DispenserInventoryAccess;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DropperBlockEntity;

/** An isolated press operation until its resolved inventory is committed. */
final class PressInventory {
    private final DropperBlockEntity press;
    private final NonNullList<ItemStack> stacks;

    PressInventory(DropperBlockEntity press) {
        this.press = press;
        stacks = NonNullList.withSize(press.getContainerSize(), ItemStack.EMPTY);
        for (int slot = 0; slot < stacks.size(); slot++) {
            stacks.set(slot, press.getItem(slot).copy());
        }
    }

    boolean take(Item item, int remaining) {
        ItemStack sample = item.getDefaultInstance();
        for (ItemStack stack : stacks) {
            if (ItemStack.isSameItemSameComponents(stack, sample)) {
                int taken = Math.min(remaining, stack.getCount());
                stack.shrink(taken);
                remaining -= taken;
                if (remaining == 0) {
                    return true;
                }
            }
        }
        return false;
    }

    boolean canStore(Item item) {
        return outputSlot(item.getDefaultInstance()) >= 0;
    }

    boolean store(Item item) {
        ItemStack output = item.getDefaultInstance();
        int slot = outputSlot(output);
        if (slot < 0) {
            return false;
        }
        ItemStack existing = stacks.get(slot);
        if (existing.isEmpty()) {
            stacks.set(slot, output);
        } else {
            existing.grow(1);
        }
        return true;
    }

    private int outputSlot(ItemStack output) {
        int empty = -1;
        int limit = Math.min(press.getMaxStackSize(), output.getMaxStackSize());
        for (int slot = 0; slot < stacks.size(); slot++) {
            ItemStack stack = stacks.get(slot);
            if (stack.isEmpty()) {
                if (empty == -1) {
                    empty = slot;
                }
            } else if (ItemStack.isSameItemSameComponents(stack, output) && stack.getCount() < limit) {
                return slot;
            }
        }
        return empty;
    }

    void commit() {
        // Publish the complete inventory before notifying menus, hoppers or comparators.
        ((DispenserInventoryAccess) press).afterlaw$replaceItems(stacks);
        press.setChanged();
    }
}
