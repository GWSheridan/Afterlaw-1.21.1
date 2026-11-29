package io.github.gwsheridan.afterlaw.mixin;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(DispenserBlockEntity.class)
public interface DispenserInventoryAccess {
    @Invoker("setItems")
    void afterlaw$replaceItems(NonNullList<ItemStack> items);
}
