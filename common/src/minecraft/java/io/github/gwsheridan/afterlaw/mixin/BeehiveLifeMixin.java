package io.github.gwsheridan.afterlaw.mixin;

import io.github.gwsheridan.afterlaw.game.LifeFields;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BeehiveBlockEntity.class)
abstract class BeehiveLifeMixin {
    @Inject(method = "serverTick", at = @At("TAIL"))
    private static void afterlaw$tendLife(Level level, BlockPos position, BlockState state, BeehiveBlockEntity hive,
        CallbackInfo callback) {
        if (!hive.isRemoved()) {
            LifeFields.tick(level, position, hive.getBlockState());
        }
    }
}
