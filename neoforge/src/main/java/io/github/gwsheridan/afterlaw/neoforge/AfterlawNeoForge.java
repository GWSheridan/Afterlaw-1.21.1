package io.github.gwsheridan.afterlaw.neoforge;

import io.github.gwsheridan.afterlaw.game.Afterlaw;
import io.github.gwsheridan.afterlaw.game.PlumbGauge;
import io.github.gwsheridan.afterlaw.game.SurveyCommands;
import io.github.gwsheridan.afterlaw.game.SurveyReport;
import io.github.gwsheridan.afterlaw.game.SurveyServer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Afterlaw.ID)
public final class AfterlawNeoForge {
    public AfterlawNeoForge(IEventBus modBus) {
        modBus.addListener((RegisterEvent event) -> event.register(Registries.ITEM,
            Afterlaw.PLUMB_GAUGE, () -> new PlumbGauge(PacketDistributor::sendToPlayer)));
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
                event.accept(BuiltInRegistries.ITEM.get(Afterlaw.PLUMB_GAUGE));
            }
        });
        modBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar(Integer.toString(Afterlaw.PROTOCOL))
            .playToClient(SurveyReport.TYPE, SurveyReport.CODEC, (report, context) -> report.display(context.player())));
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener((RegisterCommandsEvent event) ->
            SurveyCommands.register(event.getDispatcher(), PacketDistributor::sendToPlayer));
        gameBus.addListener((ServerStartedEvent event) -> SurveyServer.start(event.getServer()));
        gameBus.addListener((ServerStoppedEvent event) -> SurveyServer.stop(event.getServer()));
        gameBus.addListener((ServerTickEvent.Post event) -> SurveyServer.tick(event.getServer()));
    }
}
