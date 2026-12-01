package io.github.gwsheridan.afterlaw.mixin;

import io.github.gwsheridan.afterlaw.game.ResonanceListener;
import net.minecraft.world.level.block.entity.CalibratedSculkSensorBlockEntity;
import net.minecraft.world.level.block.entity.SculkSensorBlockEntity;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SculkSensorBlockEntity.class)
abstract class SculkResonanceMixin {
    @Unique
    private ResonanceListener afterlaw$resonanceListener;

    @Inject(method = "getListener()Lnet/minecraft/world/level/gameevent/vibrations/VibrationSystem$Listener;",
        at = @At("RETURN"), cancellable = true)
    private void afterlaw$calibratedListener(CallbackInfoReturnable<VibrationSystem.Listener> callback) {
        if ((Object) this instanceof CalibratedSculkSensorBlockEntity sensor) {
            // The game registers and unregisters this listener by instance.
            if (afterlaw$resonanceListener == null) {
                afterlaw$resonanceListener = new ResonanceListener(sensor);
            }
            callback.setReturnValue(afterlaw$resonanceListener);
        }
    }
}
