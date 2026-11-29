package io.github.gwsheridan.afterlaw.forge;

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
}
