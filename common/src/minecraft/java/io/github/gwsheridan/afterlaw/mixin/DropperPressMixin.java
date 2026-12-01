package io.github.gwsheridan.afterlaw.mixin;

import io.github.gwsheridan.afterlaw.game.DropperStations;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.DropperBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DropperBlock.class)
abstract class DropperPressMixin {
    @Inject(method = "dispenseFrom", at = @At("HEAD"), cancellable = true)
    private void afterlaw$pressOnPulse(ServerLevel level, BlockState state, BlockPos position, CallbackInfo callback) {
        if (DropperStations.tryHandlePulse(level, position, state)) {
            callback.cancel();
        }
    }
}
