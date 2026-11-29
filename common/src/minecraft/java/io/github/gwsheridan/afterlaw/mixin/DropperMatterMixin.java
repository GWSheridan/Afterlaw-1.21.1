package io.github.gwsheridan.afterlaw.mixin;

import io.github.gwsheridan.afterlaw.game.MatterPress;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.DropperBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DropperBlock.class)
abstract class DropperMatterMixin {
    @Inject(method = "dispenseFrom", at = @At("HEAD"), cancellable = true)
    private void afterlaw$pressOnPulse(ServerLevel level, BlockState state, BlockPos position, CallbackInfo callback) {
        if (MatterPress.tryHandlePulse(level, state, position)) {
            callback.cancel();
        }
    }
}
