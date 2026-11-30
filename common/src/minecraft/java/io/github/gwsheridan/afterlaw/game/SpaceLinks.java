package io.github.gwsheridan.afterlaw.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public final class SpaceLinks {
    private static final int RANGE = 32;
    private static final int COOLDOWN = 40;
    private static final TagKey<Block> BASES = FoundationEnvironment.blockTag("space_bases");

    private SpaceLinks() {}

    public static boolean tryUse(UseOnContext context) {
        var player = context.getPlayer();
        var compass = context.getItemInHand();
        var tracker = compass.get(DataComponents.LODESTONE_TRACKER);
        var origin = context.getClickedPos();
        var level = context.getLevel();
        if (player == null || !player.isShiftKeyDown() || context.getHand() != InteractionHand.MAIN_HAND
            || !compass.is(Items.COMPASS) || tracker == null || !level.getBlockState(origin).is(Blocks.LODESTONE)
            || !FoundationEnvironment.matches(level, origin.below(), BASES)) {
            return false;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            travel(serverPlayer, origin, tracker.target().orElse(null));
        }
        return true;
    }

    private static void travel(ServerPlayer player, BlockPos origin, GlobalPos target) {
        ServerLevel level = player.serverLevel();
        if (!player.isAlive() || player.isSpectator() || player.isPassenger() || player.isVehicle()
            || player.isSleeping() || player.isFallFlying()) {
            announce(player, "traveller");
            return;
        }
        if (player.getCooldowns().isOnCooldown(Items.ENDER_PEARL)) {
            announce(player, "cooldown");
            return;
        }
        var fuel = player.getOffhandItem();
        if (!fuel.is(Items.ENDER_PEARL)) {
            announce(player, "fuel");
            return;
        }
        if (target == null) {
            announce(player, "unavailable");
            return;
        }
        BlockPos destination = target.pos();
        if (!target.dimension().equals(level.dimension()) || destination.equals(origin)
            || origin.distSqr(destination) > RANGE * RANGE) {
            announce(player, "range", RANGE);
            return;
        }
        var chunk = FoundationEnvironment.loadedChunk(level, destination);
        if (!level.isInWorldBounds(destination.above(2)) || chunk == null
            || !chunk.getBlockState(destination).is(Blocks.LODESTONE)
            || !chunk.getBlockState(destination.below()).is(BASES)) {
            announce(player, "unavailable");
            return;
        }

        Vec3 arrival = Vec3.atBottomCenterOf(destination.above());
        var bounds = player.getDimensions(Pose.STANDING).makeBoundingBox(arrival);
        if (!chunk.getBlockState(destination.above()).isAir() || !chunk.getBlockState(destination.above(2)).isAir()
            || !level.getWorldBorder().isWithinBounds(bounds) || !level.noCollision(player, bounds)
            || !level.getEntities(player, bounds, entity -> entity instanceof LivingEntity && !entity.isSpectator()).isEmpty()) {
            announce(player, "blocked");
            return;
        }

        player.teleportTo(arrival.x, arrival.y, arrival.z);
        if (player.position().distanceToSqr(arrival) > 1.0e-6) {
            announce(player, "unavailable");
            return;
        }
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        fuel.consume(1, player);
        player.getCooldowns().addCooldown(Items.ENDER_PEARL, COOLDOWN);
        level.playSound(null, origin, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.0F);
        level.playSound(null, destination, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.0F);
        announce(player, "arrived");
    }

    private static void announce(ServerPlayer player, String event, Object... arguments) {
        player.displayClientMessage(Component.translatable("message.afterlaw.space." + event, arguments), true);
    }
}
