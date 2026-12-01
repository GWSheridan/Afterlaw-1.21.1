package io.github.gwsheridan.afterlaw.game;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.gwsheridan.afterlaw.foundation.SurveySettings;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.BiConsumer;

public final class SurveyCommands {
    private SurveyCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> commands,
                                BiConsumer<ServerPlayer, SurveyReport> send,
                                BiConsumer<ServerPlayer, AtlasReport> sendAtlas) {
        commands.register(Commands.literal("afterlaw")
            .then(Commands.literal("survey").executes(context -> survey(context.getSource(), false, send))
                .then(Commands.literal("field").executes(context -> survey(context.getSource(), true, send))))
            .then(Commands.literal("atlas").executes(context -> atlas(context.getSource(), sendAtlas)))
            .then(Commands.literal("time").executes(context -> SurveyServer.startTimeTrial(context.getSource().getPlayerOrException())))
            .then(Commands.literal("settings").requires(source -> source.hasPermission(2))
                .executes(context -> show(context.getSource(), SurveyData.get(context.getSource().getServer())))
                .then(Commands.literal("range").then(Commands.argument("blocks", IntegerArgumentType.integer(
                        SurveySettings.MINIMUM_RANGE, SurveySettings.MAXIMUM_RANGE))
                    .executes(context -> configureRange(context.getSource(), IntegerArgumentType.getInteger(context, "blocks")))))
                .then(Commands.literal("probes").then(Commands.argument("count", IntegerArgumentType.integer(
                        1, SurveySettings.MAXIMUM_PROBES))
                    .executes(context -> configureProbes(context.getSource(), IntegerArgumentType.getInteger(context, "count")))))));
    }

    private static int survey(CommandSourceStack source, boolean field,
                              BiConsumer<ServerPlayer, SurveyReport> send) throws CommandSyntaxException {
        var player = source.getPlayerOrException();
        var data = SurveyData.get(source.getServer());
        if (data.readOnly()) {
            return readOnly(source);
        }
        SurveyServer.sendStatus(player, data, field, send);
        return 1;
    }

    private static int configureRange(CommandSourceStack source, int range) {
        SurveyData data = SurveyData.get(source.getServer());
        if (data.readOnly()) {
            return readOnly(source);
        }
        data.configure(new SurveySettings(range, data.settings().concurrentProbes()));
        return show(source, data);
    }

    private static int atlas(CommandSourceStack source, BiConsumer<ServerPlayer, AtlasReport> send) throws CommandSyntaxException {
        var player = source.getPlayerOrException();
        var data = SurveyData.get(source.getServer());
        if (data.readOnly()) {
            return readOnly(source);
        }
        var progress = data.progress(player.getUUID());
        SurveyServer.awardDiscoveries(player, progress);
        var time = TimeResearchData.get(source.getServer()).progress(player.getUUID());
        TimeTrials.awardDiscoveries(player, time);
        send.accept(player, new AtlasReport(progress, data.settings().maximumBlocks(), time));
        return 1;
    }

    private static int configureProbes(CommandSourceStack source, int probes) {
        SurveyData data = SurveyData.get(source.getServer());
        if (data.readOnly()) {
            return readOnly(source);
        }
        data.configure(new SurveySettings(data.settings().maximumBlocks(), probes));
        return show(source, data);
    }

    private static int show(CommandSourceStack source, SurveyData data) {
        if (data.readOnly()) {
            return readOnly(source);
        }
        SurveySettings settings = data.settings();
        Component message = Component.translatableWithFallback("message.afterlaw.settings",
            "Survey range %s blocks, up to %s simultaneous test weights.",
            settings.maximumBlocks(), settings.concurrentProbes());
        if (source.getEntity() instanceof ServerPlayer player) {
            player.displayClientMessage(message, true);
        } else {
            source.sendSuccess(() -> message, false);
        }
        return 1;
    }

    private static int readOnly(CommandSourceStack source) {
        Component message = Component.translatableWithFallback("message.afterlaw.survey.read_only",
            "AFTERLAW survey data could not be read. Check the server log.");
        if (source.getEntity() instanceof ServerPlayer player) {
            player.displayClientMessage(message, true);
        } else {
            source.sendFailure(message);
        }
        return 0;
    }
}
