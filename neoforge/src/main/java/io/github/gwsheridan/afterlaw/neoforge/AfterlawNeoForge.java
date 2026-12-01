package io.github.gwsheridan.afterlaw.neoforge;

import io.github.gwsheridan.afterlaw.client.FoundationAtlasScreen;
import io.github.gwsheridan.afterlaw.game.Afterlaw;
import io.github.gwsheridan.afterlaw.game.AtlasReport;
import io.github.gwsheridan.afterlaw.game.EnergyCellBlock;
import io.github.gwsheridan.afterlaw.game.MatterBlock;
import io.github.gwsheridan.afterlaw.game.PhotometerBlock;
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
        modBus.addListener((RegisterEvent event) -> {
            event.register(Registries.ITEM, Afterlaw.PLUMB_GAUGE, () -> new PlumbGauge(PacketDistributor::sendToPlayer));
            event.register(Registries.BLOCK, EnergyCellBlock.ID, EnergyCellBlock::createBlock);
            event.register(Registries.ITEM, EnergyCellBlock.ID, EnergyCellBlock::createItem);
            event.register(Registries.BLOCK_ENTITY_TYPE, EnergyCellBlock.ID, EnergyCellBlock::createType);
            event.register(Registries.BLOCK, PhotometerBlock.ID, PhotometerBlock::createBlock);
            event.register(Registries.ITEM, PhotometerBlock.ID, PhotometerBlock::createItem);
            for (MatterBlock material : MatterBlock.values()) {
                event.register(Registries.BLOCK, material.id(), material::createBlock);
                event.register(Registries.ITEM, material.id(), material::createItem);
            }
        });
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
                event.accept(BuiltInRegistries.ITEM.get(Afterlaw.PLUMB_GAUGE));
            } else if (event.getTabKey().equals(CreativeModeTabs.REDSTONE_BLOCKS)) {
                event.accept(BuiltInRegistries.ITEM.get(EnergyCellBlock.ID));
                event.accept(BuiltInRegistries.ITEM.get(PhotometerBlock.ID));
            } else if (event.getTabKey().equals(CreativeModeTabs.BUILDING_BLOCKS)) {
                for (MatterBlock material : MatterBlock.values()) {
                    event.accept(material.item());
                }
            }
        });
        modBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar(Integer.toString(Afterlaw.PROTOCOL))
            .playToClient(SurveyReport.TYPE, SurveyReport.CODEC, (report, context) -> report.display(context.player()))
            .playToClient(AtlasReport.TYPE, AtlasReport.CODEC, (report, context) -> FoundationAtlasScreen.open(report)));
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener((RegisterCommandsEvent event) ->
            SurveyCommands.register(event.getDispatcher(), PacketDistributor::sendToPlayer, PacketDistributor::sendToPlayer));
        gameBus.addListener((ServerStartedEvent event) -> SurveyServer.start(event.getServer()));
        gameBus.addListener((ServerStoppedEvent event) -> SurveyServer.stop(event.getServer()));
        gameBus.addListener((ServerTickEvent.Post event) -> SurveyServer.tick(event.getServer()));
    }
}
