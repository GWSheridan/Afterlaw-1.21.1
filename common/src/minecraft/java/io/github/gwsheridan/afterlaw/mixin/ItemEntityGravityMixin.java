package io.github.gwsheridan.afterlaw.mixin;

import io.github.gwsheridan.afterlaw.game.GravityFields;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
abstract class ItemEntityGravityMixin {
    @Inject(method = "getDefaultGravity", at = @At("RETURN"), cancellable = true)
    private void afterlaw$applyGravityField(CallbackInfoReturnable<Double> callback) {
        double vanilla = callback.getReturnValueD();
        double field = GravityFields.itemGravity((ItemEntity) (Object) this, vanilla);
        if (field != vanilla) {
            callback.setReturnValue(field);
        }
    }
}
