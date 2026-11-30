package io.github.gwsheridan.afterlaw.mixin;

import io.github.gwsheridan.afterlaw.game.SpaceLinks;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CompassItem.class)
abstract class CompassSpaceMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void afterlaw$openSpaceLink(UseOnContext context, CallbackInfoReturnable<InteractionResult> callback) {
        if (SpaceLinks.tryUse(context)) {
            callback.setReturnValue(InteractionResult.sidedSuccess(context.getLevel().isClientSide));
        }
    }
}
