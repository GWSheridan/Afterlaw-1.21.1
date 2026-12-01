package io.github.gwsheridan.afterlaw.forge;

import io.github.gwsheridan.afterlaw.client.FoundationAtlasScreen;
import io.github.gwsheridan.afterlaw.game.AtlasReport;
import io.github.gwsheridan.afterlaw.game.SurveyReport;
import net.minecraft.client.Minecraft;

final class AfterlawForgeClient {
    private AfterlawForgeClient() {}

    static void receive(SurveyReport report) {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            report.display(player);
        }
    }

    static void receive(AtlasReport report) {
        FoundationAtlasScreen.open(report);
    }
}
