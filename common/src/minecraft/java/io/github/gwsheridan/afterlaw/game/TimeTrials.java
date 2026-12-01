package io.github.gwsheridan.afterlaw.game;

import io.github.gwsheridan.afterlaw.foundation.ProcessRate;
import io.github.gwsheridan.afterlaw.foundation.TimeProgress;
import io.github.gwsheridan.afterlaw.foundation.TimeResearch;
import io.github.gwsheridan.afterlaw.mixin.FurnaceResearchAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

final class TimeTrials {
    private static final int MAX_ACTIVE = 32;
    private final Map<UUID, Trial> active = new HashMap<>();

    int start(ServerPlayer player) {
        if (TimeResearchData.get(player.server).readOnly()) {
            return notice(player, "read_only");
        }
        if (active.containsKey(player.getUUID())) {
            return notice(player, "active");
        }
        if (active.size() >= MAX_ACTIVE) {
            return notice(player, "busy");
        }
        if (!(player.pick(5, 1.0F, false) instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return notice(player, "setup");
        }
        var level = player.serverLevel();
        var position = hit.getBlockPos();
        var chunk = FoundationEnvironment.loadedChunk(level, position);
        if (chunk == null || !chunk.getBlockState(position).is(Blocks.FURNACE)
            || chunk.getBlockState(position).getValue(AbstractFurnaceBlock.LIT)
            || !(chunk.getBlockEntity(position, LevelChunk.EntityCreationType.CHECK) instanceof AbstractFurnaceBlockEntity furnace)
            || ((FurnaceResearchAccess) furnace).afterlaw$cookingProgress() != 0
            || !inputReady(furnace) || !furnace.getItem(1).isEmpty() || !furnace.getItem(2).isEmpty()) {
            return notice(player, "setup");
        }
        var rate = TimeFields.rate(level, position);
        active.put(player.getUUID(), new Trial(level, position, furnace, rate));
        notice(player, "started", rateName(rate));
        return 1;
    }

    void tick(MinecraftServer server) {
        active.entrySet().removeIf(entry -> entry.getValue().advance(server.getPlayerList().getPlayer(entry.getKey())));
    }

    static void awardDiscoveries(ServerPlayer player, TimeProgress progress) {
        for (TimeResearch research : TimeResearch.values()) {
            if (research.completed(progress)) {
                SurveyServer.award(player, research.advancement());
            }
        }
    }

    private static boolean inputReady(AbstractFurnaceBlockEntity furnace) {
        ItemStack input = furnace.getItem(0);
        return input.getCount() == 1 && ItemStack.isSameItemSameComponents(input, Items.RAW_IRON.getDefaultInstance());
    }

    private static int notice(ServerPlayer player, String message, Object... arguments) {
        player.displayClientMessage(Component.translatable("message.afterlaw.time." + message, arguments), true);
        return 0;
    }

    private static Component rateName(ProcessRate rate) {
        return Component.translatable(switch (rate) {
            case NORMAL -> "atlas.afterlaw.rate.normal";
            case ACCELERATED -> "atlas.afterlaw.rate.accelerated";
            case SLOWED -> "atlas.afterlaw.rate.slowed";
        });
    }

    private static final class Trial {
        private final ServerLevel level;
        private final BlockPos position;
        private final Vec3 center;
        private final AbstractFurnaceBlockEntity furnace;
        private final FurnaceResearchAccess readings;
        private final ProcessRate rate;
        private final long opened;
        private long firstCookingTick;
        private int progress;
        private int total;

        private Trial(ServerLevel level, BlockPos position, AbstractFurnaceBlockEntity furnace, ProcessRate rate) {
            this.level = level;
            this.position = position;
            center = Vec3.atCenterOf(position);
            this.furnace = furnace;
            readings = (FurnaceResearchAccess) furnace;
            this.rate = rate;
            opened = level.getGameTime();
        }

        private boolean advance(ServerPlayer player) {
            if (player == null || !player.isAlive() || player.serverLevel() != level) {
                return true;
            }
            long tick = level.getGameTime();
            var chunk = FoundationEnvironment.loadedChunk(level, position);
            if (tick - opened >= TimeProgress.MAX_TRIAL_TICKS || player.distanceToSqr(center) > 64
                || chunk == null || chunk.getBlockEntity(position, LevelChunk.EntityCreationType.CHECK) != furnace
                || TimeFields.rate(level, position) != rate) {
                return cancel(player);
            }

            int updates = rate.updates(tick);
            ItemStack output = furnace.getItem(2);
            if (!output.isEmpty()) {
                if (progress == 0 || progress + updates < total || !furnace.getItem(0).isEmpty()
                    || !output.is(Items.IRON_INGOT) || output.getCount() != 1) {
                    return cancel(player);
                }
                int elapsed = (int) (tick - firstCookingTick + 1);
                var result = TimeResearchData.get(player.server).record(player.getUUID(), rate, elapsed);
                awardDiscoveries(player, result);
                notice(player, "recorded", rateName(rate), result.ticks(rate));
                return true;
            }
            int current = readings.afterlaw$cookingProgress();
            if (!inputReady(furnace)) {
                return cancel(player);
            }
            if (progress == 0 && current == 0) {
                return false;
            }
            if (current != progress + updates || (progress != 0 && readings.afterlaw$cookingTotalTime() != total)) {
                return cancel(player);
            }
            if (progress == 0) {
                firstCookingTick = tick;
                total = readings.afterlaw$cookingTotalTime();
            }
            progress = current;
            return false;
        }

        private static boolean cancel(ServerPlayer player) {
            notice(player, "interrupted");
            return true;
        }
    }
}
