package io.github.gwsheridan.afterlaw.fabric;

import io.github.gwsheridan.afterlaw.game.Afterlaw;
import io.github.gwsheridan.afterlaw.game.AtlasReport;
import io.github.gwsheridan.afterlaw.game.EnergyCellBlock;
import io.github.gwsheridan.afterlaw.game.MatterBlock;
import io.github.gwsheridan.afterlaw.game.PhotometerBlock;
import io.github.gwsheridan.afterlaw.game.PlumbGauge;
import io.github.gwsheridan.afterlaw.game.SurveyCommands;
import io.github.gwsheridan.afterlaw.game.SurveyReport;
import io.github.gwsheridan.afterlaw.game.SurveyServer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;

public final class AfterlawFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(SurveyReport.TYPE, SurveyReport.CODEC);
        PayloadTypeRegistry.playS2C().register(AtlasReport.TYPE, AtlasReport.CODEC);
        var gauge = Registry.register(BuiltInRegistries.ITEM, Afterlaw.PLUMB_GAUGE,
            new PlumbGauge(AfterlawFabric::sendReport));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
            .register(group -> group.accept(gauge));
        for (MatterBlock material : MatterBlock.values()) {
            Registry.register(BuiltInRegistries.BLOCK, material.id(), material.createBlock());
            Registry.register(BuiltInRegistries.ITEM, material.id(), material.createItem());
        }
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(group -> {
            for (MatterBlock material : MatterBlock.values()) {
                group.accept(material.item());
            }
        });
        Registry.register(BuiltInRegistries.BLOCK, EnergyCellBlock.ID, EnergyCellBlock.createBlock());
        var cell = Registry.register(BuiltInRegistries.ITEM, EnergyCellBlock.ID, EnergyCellBlock.createItem());
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, EnergyCellBlock.ID, EnergyCellBlock.createType());
        Registry.register(BuiltInRegistries.BLOCK, PhotometerBlock.ID, PhotometerBlock.createBlock());
        var photometer = Registry.register(BuiltInRegistries.ITEM, PhotometerBlock.ID, PhotometerBlock.createItem());
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(group -> {
            group.accept(cell);
            group.accept(photometer);
        });
        CommandRegistrationCallback.EVENT.register((commands, registries, environment) ->
            SurveyCommands.register(commands, AfterlawFabric::sendReport, AfterlawFabric::sendAtlas));
        ServerLifecycleEvents.SERVER_STARTED.register(SurveyServer::start);
        ServerLifecycleEvents.SERVER_STOPPED.register(SurveyServer::stop);
        ServerTickEvents.END_SERVER_TICK.register(SurveyServer::tick);
    }

    private static void sendReport(ServerPlayer player, SurveyReport report) {
        if (ServerPlayNetworking.canSend(player, SurveyReport.TYPE)) {
            ServerPlayNetworking.send(player, report);
        } else {
            player.displayClientMessage(Component.literal("Use the server's AFTERLAW version to view survey readings."), true);
        }
    }

    private static void sendAtlas(ServerPlayer player, AtlasReport report) {
        if (ServerPlayNetworking.canSend(player, AtlasReport.TYPE)) {
            ServerPlayNetworking.send(player, report);
        } else {
            player.displayClientMessage(Component.translatableWithFallback("atlas.afterlaw.version",
                "Use the server's AFTERLAW version to open the Foundation Atlas."), true);
        }
    }
}
