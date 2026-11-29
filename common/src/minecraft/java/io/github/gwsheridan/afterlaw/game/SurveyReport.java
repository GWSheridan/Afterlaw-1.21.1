package io.github.gwsheridan.afterlaw.game;

import io.github.gwsheridan.afterlaw.foundation.ObserverProgress;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;

public record SurveyReport(int distance, int ticks, int nearTicks, int farTicks, int range)
    implements CustomPacketPayload {
    public static final Type<SurveyReport> TYPE = new Type<>(Afterlaw.id("survey_report"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SurveyReport> CODEC =
        StreamCodec.ofMember(SurveyReport::write, SurveyReport::read);

    public SurveyReport(int distance, int ticks, ObserverProgress progress, int range) {
        this(distance, ticks, progress.nearTicks(), progress.farTicks(), range);
    }

    private static SurveyReport read(FriendlyByteBuf buffer) {
        return new SurveyReport(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
            buffer.readVarInt(), buffer.readVarInt());
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(distance);
        buffer.writeVarInt(ticks);
        buffer.writeVarInt(nearTicks);
        buffer.writeVarInt(farTicks);
        buffer.writeVarInt(range);
    }

    @Override
    public Type<SurveyReport> type() {
        return TYPE;
    }

    public void display(Player player) {
        Component shortDrop = sample(nearTicks);
        Component longDrop = sample(farTicks);
        Component message = ticks > 0
            ? Component.translatable("message.afterlaw.survey.impact",
                String.format(Locale.ROOT, "%.2f", distance / 1000.0), ticks, shortDrop, longDrop)
            : Component.translatable("message.afterlaw.survey.progress", shortDrop, longDrop, range);
        player.displayClientMessage(message, true);
    }

    private static Component sample(int ticks) {
        return ticks == 0 ? Component.translatable("message.afterlaw.survey.unmeasured")
            : Component.translatable("message.afterlaw.survey.ticks", ticks);
    }
}
