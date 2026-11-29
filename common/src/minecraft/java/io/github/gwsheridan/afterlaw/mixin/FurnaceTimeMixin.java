package io.github.gwsheridan.afterlaw.mixin;

import io.github.gwsheridan.afterlaw.game.TimeFields;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlock.class)
abstract class FurnaceTimeMixin {
    @Inject(method = "createFurnaceTicker", at = @At("RETURN"), cancellable = true)
    private static <T extends BlockEntity> void afterlaw$wrapFurnaceTicker(Level level, BlockEntityType<T> type,
        BlockEntityType<? extends AbstractFurnaceBlockEntity> expected,
        CallbackInfoReturnable<BlockEntityTicker<T>> callback) {
        var ticker = callback.getReturnValue();
        if (ticker != null && (type == BlockEntityType.FURNACE || type == BlockEntityType.BLAST_FURNACE
            || type == BlockEntityType.SMOKER)) {
            callback.setReturnValue(TimeFields.wrap(ticker));
        }
    }
}
