package io.github.gwsheridan.afterlaw.mixin;

import io.github.gwsheridan.afterlaw.game.MatterPress;
import io.github.gwsheridan.afterlaw.game.ProbabilityPress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DropperBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DropperBlock.class)
abstract class DropperPressMixin {
    @Inject(method = "dispenseFrom", at = @At("HEAD"), cancellable = true)
    private void afterlaw$pressOnPulse(ServerLevel level, BlockState state, BlockPos position, CallbackInfo callback) {
        if (state.getValue(DispenserBlock.FACING) != Direction.DOWN) {
            return;
        }
        var press = level.getBlockEntity(position, BlockEntityType.DROPPER).orElse(null);
        if (press != null && (MatterPress.tryHandlePulse(level, position, press)
            || ProbabilityPress.tryHandlePulse(level, position, press))) {
            callback.cancel();
        }
    }
}
