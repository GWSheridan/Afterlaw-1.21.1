package io.github.gwsheridan.afterlaw.mixin;

import io.github.gwsheridan.afterlaw.game.GravityFields;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
abstract class LivingEntityGravityMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void afterlaw$updateGravityField(CallbackInfo callback) {
        GravityFields.updateLiving((LivingEntity) (Object) this);
    }
}
