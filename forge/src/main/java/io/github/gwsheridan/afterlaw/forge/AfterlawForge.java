package io.github.gwsheridan.afterlaw.forge;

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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.RegisterEvent;

@Mod(Afterlaw.ID)
public final class AfterlawForge {
    private static final SimpleChannel NETWORK = ChannelBuilder.named(SurveyReport.TYPE.id())
        .networkProtocolVersion(Afterlaw.PROTOCOL).simpleChannel();

    public AfterlawForge(FMLJavaModLoadingContext loading) {
        var modBus = loading.getModEventBus();
        modBus.addListener((RegisterEvent event) -> {
            event.register(Registries.ITEM, Afterlaw.PLUMB_GAUGE, () -> new PlumbGauge(AfterlawForge::send));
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
        NETWORK.messageBuilder(SurveyReport.class, NetworkDirection.PLAY_TO_CLIENT)
            .codec(SurveyReport.CODEC)
            .consumerMainThread((report, context) -> {
                if (FMLEnvironment.dist == Dist.CLIENT) {
                    AfterlawForgeClient.receive(report);
                }
            })
            .add();
        NETWORK.messageBuilder(AtlasReport.class, NetworkDirection.PLAY_TO_CLIENT)
            .codec(AtlasReport.CODEC)
            .consumerMainThread((report, context) -> {
                if (FMLEnvironment.dist == Dist.CLIENT) {
                    AfterlawForgeClient.receive(report);
                }
            })
            .add();
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener((RegisterCommandsEvent event) ->
            SurveyCommands.register(event.getDispatcher(), AfterlawForge::send, AfterlawForge::sendAtlas));
        gameBus.addListener((ServerStartedEvent event) -> SurveyServer.start(event.getServer()));
        gameBus.addListener((ServerStoppedEvent event) -> SurveyServer.stop(event.getServer()));
        gameBus.addListener((TickEvent.ServerTickEvent.Post event) -> SurveyServer.tick(event.getServer()));
    }

    private static void send(ServerPlayer player, SurveyReport report) {
        NETWORK.send(report, PacketDistributor.PLAYER.with(player));
    }

    private static void sendAtlas(ServerPlayer player, AtlasReport report) {
        NETWORK.send(report, PacketDistributor.PLAYER.with(player));
    }
}
