package io.github.gwsheridan.afterlaw.fabric;

import io.github.gwsheridan.afterlaw.game.Afterlaw;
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
import net.minecraft.world.item.CreativeModeTabs;

public final class AfterlawFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(SurveyReport.TYPE, SurveyReport.CODEC);
        var gauge = Registry.register(BuiltInRegistries.ITEM, Afterlaw.PLUMB_GAUGE,
            new PlumbGauge(ServerPlayNetworking::send));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
            .register(group -> group.accept(gauge));
        CommandRegistrationCallback.EVENT.register((commands, registries, environment) ->
            SurveyCommands.register(commands, ServerPlayNetworking::send));
        ServerLifecycleEvents.SERVER_STARTED.register(SurveyServer::start);
        ServerLifecycleEvents.SERVER_STOPPED.register(SurveyServer::stop);
        ServerTickEvents.END_SERVER_TICK.register(SurveyServer::tick);
    }
}
