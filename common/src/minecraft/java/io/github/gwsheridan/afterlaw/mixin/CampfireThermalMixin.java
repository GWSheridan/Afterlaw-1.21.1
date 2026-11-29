package io.github.gwsheridan.afterlaw.mixin;

import io.github.gwsheridan.afterlaw.game.ThermalFields;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CampfireBlock.class)
abstract class CampfireThermalMixin {
    @Inject(method = "getTicker", at = @At("RETURN"), cancellable = true)
    private <T extends BlockEntity> void afterlaw$wrapCampfireTicker(Level level, BlockState state,
        BlockEntityType<T> type, CallbackInfoReturnable<BlockEntityTicker<T>> callback) {
        var ticker = callback.getReturnValue();
        if (!level.isClientSide && ticker != null && type == BlockEntityType.CAMPFIRE && ThermalFields.isCampfire(state)) {
            callback.setReturnValue(ThermalFields.wrap(ticker));
        }
    }
}
