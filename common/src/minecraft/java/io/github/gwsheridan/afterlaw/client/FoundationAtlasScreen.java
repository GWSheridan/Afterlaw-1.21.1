package io.github.gwsheridan.afterlaw.client;

import io.github.gwsheridan.afterlaw.foundation.GravityResearch;
import io.github.gwsheridan.afterlaw.game.AtlasReport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;
import java.util.Locale;

public final class FoundationAtlasScreen extends Screen {
    private static final int PANEL_HEIGHT = 212;
    private static final int SIDEBAR = 132;
    private static final int TEXT = 0xfff3efff;
    private static final int MUTED = 0xffb5b0c8;
    private static final int ACCENT = 0xffc5afff;
    private static final int COMPLETE = 0xff97dec3;
    private static final int LINE = 0xff48405e;

    private final EnumMap<GravityResearch, StudyButton> studies = new EnumMap<>(GravityResearch.class);
    private AtlasReport report;
    private GravityResearch selected;
    private EditBox search;
    private int left;
    private int top;
    private int panelWidth;

    private FoundationAtlasScreen(AtlasReport report) {
        super(label("title"));
        this.report = report;
        selected = GravityResearch.RESEARCHER;
        for (GravityResearch study : GravityResearch.values()) {
            if (!study.completed(report.progress())) {
                selected = study;
                break;
            }
        }
    }

    public static void open(AtlasReport report) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }
        if (client.screen instanceof FoundationAtlasScreen atlas) {
            atlas.report = report;
            atlas.filter(atlas.search.getValue());
        } else {
            client.setScreen(new FoundationAtlasScreen(report));
        }
    }

    @Override
    protected void init() {
        panelWidth = Math.min(464, width - 16);
        left = (width - panelWidth) / 2;
        top = (height - PANEL_HEIGHT) / 2;
        String query = search == null ? "" : search.getValue();
        search = new EditBox(font, left + 12, top + 57, SIDEBAR - 14, 18, label("search"));
        search.setMaxLength(64);
        search.setHint(label("search"));
        search.setValue(query);
        addRenderableWidget(search);
        studies.clear();
        for (GravityResearch study : GravityResearch.values()) {
            var button = new StudyButton(study);
            studies.put(study, button);
            addRenderableWidget(button);
        }
        addRenderableWidget(Button.builder(label("close"), button -> onClose())
            .bounds(left + panelWidth - 57, top + 8, 46, 18).build());
        addRenderableWidget(Button.builder(label("refresh"), button -> {
            var connection = minecraft.getConnection();
            if (connection != null) {
                connection.sendCommand("afterlaw atlas");
            }
        }).bounds(left + panelWidth - 65, top + 188, 54, 17).build());
        search.setResponder(this::filter);
        filter(query);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void filter(String value) {
        String query = value.strip().toLowerCase(Locale.ROOT);
        GravityResearch first = null;
        int y = top + 83;
        for (var entry : studies.entrySet()) {
            var study = entry.getKey();
            var button = entry.getValue();
            button.setMessage(Component.translatable("atlas.afterlaw.study_narration", title(study), status(study)));
            button.visible = title(study).getString().toLowerCase(Locale.ROOT).contains(query)
                || description(study).getString().toLowerCase(Locale.ROOT).contains(query);
            if (button.visible) {
                button.setY(y);
                y += 25;
                if (first == null) {
                    first = study;
                }
            }
        }
        if (selected == null || !studies.get(selected).visible) {
            selected = first;
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int right = left + panelWidth;
        graphics.fill(0, 0, width, height, 0xba0f0c19);
        graphics.fill(left - 1, top - 1, right + 1, top + PANEL_HEIGHT + 1, LINE);
        graphics.fill(left, top, right, top + PANEL_HEIGHT, 0xff211c30);
        graphics.fill(left, top, right, top + 2, ACCENT);
        graphics.fill(left, top + 32, right, top + 33, LINE);
        graphics.fill(left + SIDEBAR + 8, top + 33, left + SIDEBAR + 9, top + PANEL_HEIGHT, LINE);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int right = left + panelWidth;
        graphics.drawString(font, getTitle(), left + 12, top + 13, TEXT, false);
        graphics.drawString(font, Component.translatable("discipline.afterlaw.gravity"), left + 12, top + 43, ACCENT, false);

        int complete = 0;
        for (GravityResearch study : GravityResearch.values()) {
            if (study.completed(report.progress())) {
                complete++;
            }
        }
        var count = Component.translatable("atlas.afterlaw.progress", complete, studies.size());
        graphics.drawString(font, count, right - 66 - font.width(count), top + 13, MUTED, false);
        if (selected == null) {
            graphics.drawString(font, label("empty"), left + SIDEBAR + 20, top + 43, MUTED, false);
        } else {
            renderStudy(graphics, right);
        }
        if (selected != null && mouseX >= left + SIDEBAR + 20 && mouseX < right - 12) {
            if (mouseY >= top + 149 && mouseY < top + 164) {
                graphics.renderTooltip(font, label("short_range"), mouseX, mouseY);
            } else if (mouseY >= top + 164 && mouseY < top + 182) {
                graphics.renderTooltip(font, Component.translatable("atlas.afterlaw.long_range", report.range()), mouseX, mouseY);
            }
        }
    }

    private void renderStudy(GuiGraphics graphics, int right) {
        int x = left + SIDEBAR + 20;
        int contentWidth = right - x - 12;
        graphics.drawString(font, title(selected), x, top + 44, TEXT, false);
        drawWrapped(graphics, description(selected), x, top + 61, contentWidth);
        if (selected.prerequisite() != null) {
            graphics.drawString(font, Component.translatable("atlas.afterlaw.requires", title(selected.prerequisite())),
                x, top + 100, ACCENT, false);
        }
        var gear = selected.ordinal() < GravityResearch.FIELD_CALIBRATION.ordinal() ? label("gauge") : label("field_gear");
        drawWrapped(graphics, gear, x, top + 112, contentWidth);

        int baseline = x + contentWidth * 6 / 10;
        int field = x + contentWidth * 9 / 10;
        graphics.fill(x - 3, top + 134, right - 11, top + 182, 0xff171423);
        graphics.drawCenteredString(font, label("baseline"), baseline, top + 139, ACCENT);
        graphics.drawCenteredString(font, label("field"), field, top + 139, ACCENT);
        graphics.fill(x, top + 150, right - 15, top + 151, LINE);
        drawRow(graphics, x, baseline, field, top + 155, label("short"),
            report.progress().baseline().nearTicks(), report.progress().field().nearTicks());
        drawRow(graphics, x, baseline, field, top + 170, label("long"),
            report.progress().baseline().farTicks(), report.progress().field().farTicks());
    }

    private void drawWrapped(GuiGraphics graphics, Component text, int x, int y, int maxWidth) {
        for (var line : font.split(text, maxWidth)) {
            graphics.drawString(font, line, x, y, MUTED, false);
            y += 10;
        }
    }

    private void drawRow(GuiGraphics graphics, int x, int baseline, int field, int y, Component band, int before, int after) {
        graphics.drawString(font, band, x + 3, y, TEXT, false);
        graphics.drawCenteredString(font, reading(before), baseline, y, before == 0 ? MUTED : TEXT);
        graphics.drawCenteredString(font, reading(after), field, y, after == 0 ? MUTED : TEXT);
    }

    private Component status(GravityResearch study) {
        if (study.completed(report.progress())) {
            return label("complete");
        }
        return label(study.prerequisite() == null || study.prerequisite().completed(report.progress()) ? "available" : "locked");
    }

    private static Component label(String key) {
        return Component.translatable("atlas.afterlaw." + key);
    }

    private static Component title(GravityResearch study) {
        return Component.translatable("advancement.afterlaw." + study.advancement() + ".title");
    }

    private static Component description(GravityResearch study) {
        return Component.translatable("atlas.afterlaw.study." + study.advancement());
    }

    private static Component reading(int ticks) {
        return ticks == 0 ? Component.translatable("message.afterlaw.survey.unmeasured")
            : Component.translatable("message.afterlaw.survey.ticks", ticks);
    }

    private final class StudyButton extends Button {
        private final GravityResearch study;

        private StudyButton(GravityResearch study) {
            super(left + 12, top + 83, SIDEBAR - 14, 22, title(study), button -> selected = study, DEFAULT_NARRATION);
            this.study = study;
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int x = getX();
            int y = getY();
            boolean focused = study == selected || isHoveredOrFocused();
            graphics.fill(x, y, x + getWidth(), y + getHeight(), focused ? 0xff403352 : 0xff2c253a);
            int color = study.completed(report.progress()) ? COMPLETE : ACCENT;
            if (focused) {
                graphics.fill(x, y, x + 2, y + getHeight(), color);
            }
            graphics.drawString(font, title(study), x + 7, y + 3, TEXT, false);
            graphics.drawString(font, status(study), x + 7, y + 12, study.completed(report.progress()) ? COMPLETE : MUTED, false);
        }
    }
}
