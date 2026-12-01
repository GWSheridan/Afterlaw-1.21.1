package io.github.gwsheridan.afterlaw.game;

import io.github.gwsheridan.afterlaw.foundation.ObserverProgress;
import io.github.gwsheridan.afterlaw.foundation.ObserverProgress.Samples;
import io.github.gwsheridan.afterlaw.foundation.TimeProgress;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record AtlasReport(ObserverProgress progress, int range, TimeProgress time) implements CustomPacketPayload {
    public static final Type<AtlasReport> TYPE = new Type<>(Afterlaw.id("atlas_report_v2"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AtlasReport> CODEC =
        StreamCodec.ofMember(AtlasReport::write, AtlasReport::read);

    private static AtlasReport read(FriendlyByteBuf buffer) {
        Samples baseline = new Samples(buffer.readVarInt(), buffer.readVarInt());
        Samples field = new Samples(buffer.readVarInt(), buffer.readVarInt());
        int range = buffer.readVarInt();
        TimeProgress time = new TimeProgress(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt());
        return new AtlasReport(new ObserverProgress(baseline, field), range, time);
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(progress.baseline().nearTicks());
        buffer.writeVarInt(progress.baseline().farTicks());
        buffer.writeVarInt(progress.field().nearTicks());
        buffer.writeVarInt(progress.field().farTicks());
        buffer.writeVarInt(range);
        buffer.writeVarInt(time.normal());
        buffer.writeVarInt(time.accelerated());
        buffer.writeVarInt(time.slowed());
    }

    @Override
    public Type<AtlasReport> type() {
        return TYPE;
    }
}
