package io.github.gwsheridan.afterlaw.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.entity.CalibratedSculkSensorBlockEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.phys.Vec3;

public final class ResonanceListener extends VibrationSystem.Listener {
    private static final TagKey<Block> TRANSMITTER_BASES = FoundationEnvironment.blockTag("resonance_transmitter_bases");
    private static final TagKey<Block> RECEIVER_BASES = FoundationEnvironment.blockTag("resonance_receiver_bases");
    private static final int CHANNELS = 15;

    private final BlockPos receiver;

    public ResonanceListener(CalibratedSculkSensorBlockEntity sensor) {
        super(sensor);
        receiver = sensor.getBlockPos();
    }

    @Override
    public boolean handleGameEvent(ServerLevel level, Holder<GameEvent> event, GameEvent.Context context, Vec3 origin) {
        if (!isReceiver(level)) {
            return super.handleGameEvent(level, event, context, origin);
        }
        if (!event.is(GameEvent.NOTE_BLOCK_PLAY)) {
            return false;
        }
        BlockPos source = BlockPos.containing(origin);
        var chunk = FoundationEnvironment.loadedChunk(level, source);
        if (chunk == null || !FoundationEnvironment.matches(level, source.below(), TRANSMITTER_BASES)) {
            return false;
        }
        var note = chunk.getBlockState(source);
        if (!note.is(Blocks.NOTE_BLOCK)) {
            return false;
        }

        // Translate the note for this receiver only. Other listeners still get the original event.
        int channel = note.getValue(NoteBlock.NOTE) % CHANNELS + 1;
        var frequency = VibrationSystem.getResonanceEventByFrequency(channel);
        return super.handleGameEvent(level, BuiltInRegistries.GAME_EVENT.getHolderOrThrow(frequency), context, origin);
    }

    @Override
    public void forceScheduleVibration(ServerLevel level, Holder<GameEvent> event, GameEvent.Context context, Vec3 origin) {
        // Stepping directly on a sensor bypasses normal vibration dispatch.
        if (!isReceiver(level)) {
            super.forceScheduleVibration(level, event, context, origin);
        }
    }

    private boolean isReceiver(ServerLevel level) {
        return FoundationEnvironment.matches(level, receiver.below(), RECEIVER_BASES);
    }
}
