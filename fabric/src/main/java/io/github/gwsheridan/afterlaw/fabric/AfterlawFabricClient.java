package io.github.gwsheridan.afterlaw.fabric;

import io.github.gwsheridan.afterlaw.client.FoundationAtlasScreen;
import io.github.gwsheridan.afterlaw.game.AtlasReport;
import io.github.gwsheridan.afterlaw.game.SurveyReport;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class AfterlawFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(SurveyReport.TYPE,
            (report, context) -> report.display(context.player()));
        ClientPlayNetworking.registerGlobalReceiver(AtlasReport.TYPE,
            (report, context) -> FoundationAtlasScreen.open(report));
    }
}
