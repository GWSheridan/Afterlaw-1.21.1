package io.github.gwsheridan.afterlaw.mixin;

import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractFurnaceBlockEntity.class)
public interface FurnaceResearchAccess {
    @Accessor("cookingProgress")
    int afterlaw$cookingProgress();

    @Accessor("cookingTotalTime")
    int afterlaw$cookingTotalTime();
}
