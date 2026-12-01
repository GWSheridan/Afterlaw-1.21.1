package io.github.gwsheridan.afterlaw.client;

import io.github.gwsheridan.afterlaw.foundation.GravityResearch;
import io.github.gwsheridan.afterlaw.foundation.ProcessRate;
import io.github.gwsheridan.afterlaw.foundation.TimeResearch;
import io.github.gwsheridan.afterlaw.game.AtlasReport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

public final class FoundationAtlasScreen extends Screen {
    private static final int PANEL_HEIGHT = 212;
    private static final int SIDEBAR = 132;
    private static final int TEXT = 0xfff3efff;
    private static final int MUTED = 0xffb5b0c8;
    private static final int ACCENT = 0xffc5afff;
    private static final int COMPLETE = 0xff97dec3;
    private static final int LINE = 0xff48405e;

    private final Map<Study, StudyButton> studies = new LinkedHashMap<>();
    private AtlasReport report;
    private Study selected;
    private boolean timeChapter;
    private EditBox search;
    private int left;
    private int top;
    private int panelWidth;

    private FoundationAtlasScreen(AtlasReport report) {
        super(label("title"));
        this.report = report;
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
        String oldSelection = selected == null ? "" : selected.id();
        studies.clear();
        List<Study> entries = timeChapter ? timeStudies() : gravityStudies();
        selected = entries.stream().filter(study -> study.id().equals(oldSelection)).findFirst()
            .orElseGet(() -> entries.stream().filter(study -> !study.completed().test(report)).findFirst()
                .orElse(entries.getLast()));
        for (Study study : entries) {
            var button = new StudyButton(study);
            studies.put(study, button);
            addRenderableWidget(button);
        }
        addChapterTab(false, "gravity", left + 12);
        addChapterTab(true, "time", left + 73);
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

    private void addChapterTab(boolean time, String discipline, int x) {
        var button = Button.builder(Component.translatable("discipline.afterlaw." + discipline), pressed -> {
            timeChapter = time;
            selected = null;
            clearWidgets();
            init();
        }).bounds(x, top + 38, 57, 16).build();
        button.active = time != timeChapter;
        addRenderableWidget(button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void filter(String value) {
        String query = value.strip().toLowerCase(Locale.ROOT);
        Study first = null;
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
        int complete = 0;
        for (Study study : studies.keySet()) {
            if (study.completed().test(report)) {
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
        if (!timeChapter && selected != null && mouseX >= left + SIDEBAR + 20 && mouseX < right - 12) {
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
        if (selected.requirement() != null) {
            graphics.drawString(font, selected.requirement(), x, top + 100, ACCENT, false);
        }
        drawWrapped(graphics, label(selected.gear()), x, top + 112, contentWidth);
        if (timeChapter) {
            renderTime(graphics, x, right);
        } else {
            renderGravity(graphics, x, contentWidth, right);
        }
    }

    private void renderGravity(GuiGraphics graphics, int x, int contentWidth, int right) {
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

    private void renderTime(GuiGraphics graphics, int x, int right) {
        graphics.fill(x - 3, top + 134, right - 11, top + 183, 0xff171423);
        graphics.drawString(font, label("elapsed"), x + 3, top + 137, ACCENT, false);
        int y = top + 149;
        for (ProcessRate rate : ProcessRate.values()) {
            int ticks = report.time().ticks(rate);
            graphics.drawString(font, label("rate." + rate.name().toLowerCase(Locale.ROOT)), x + 3, y, TEXT, false);
            var value = reading(ticks);
            graphics.drawString(font, value, right - 18 - font.width(value), y, ticks == 0 ? MUTED : TEXT, false);
            y += 11;
        }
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

    private Component status(Study study) {
        if (study.completed().test(report)) {
            return label("complete");
        }
        return label(study.available().test(report) ? "available" : "locked");
    }

    private static Component label(String key) {
        return Component.translatable("atlas.afterlaw." + key);
    }

    private static Component title(Study study) {
        return advancementTitle(study.id());
    }

    private static Component advancementTitle(String id) {
        return Component.translatable("advancement.afterlaw." + id + ".title");
    }

    private static Component description(Study study) {
        return label("study." + study.id());
    }

    private static List<Study> gravityStudies() {
        return Arrays.stream(GravityResearch.values()).map(study -> {
            var parent = study.prerequisite();
            return new Study(study.advancement(),
                study.ordinal() < GravityResearch.FIELD_CALIBRATION.ordinal() ? "gauge" : "field_gear",
                parent == null ? null : require(parent.advancement()), snapshot -> study.completed(snapshot.progress()),
                snapshot -> parent == null || parent.completed(snapshot.progress()));
        }).toList();
    }

    private static List<Study> timeStudies() {
        return Arrays.stream(TimeResearch.values()).map(study -> {
            Component requirement = switch (study) {
                case BASELINE -> null;
                case ACCELERATION, DILATION -> require(TimeResearch.BASELINE.advancement());
                case TIMEKEEPER -> label("requires_both_rates");
            };
            return new Study(study.advancement(), study == TimeResearch.BASELINE ? "furnace_gear" : "time_field_gear",
                requirement, snapshot -> study.completed(snapshot.time()), snapshot -> study.available(snapshot.time()));
        }).toList();
    }

    private static Component require(String id) {
        return Component.translatable("atlas.afterlaw.requires", advancementTitle(id));
    }

    private static Component reading(int ticks) {
        return ticks == 0 ? Component.translatable("message.afterlaw.survey.unmeasured")
            : Component.translatable("message.afterlaw.survey.ticks", ticks);
    }

    private record Study(String id, String gear, Component requirement, Predicate<AtlasReport> completed,
                         Predicate<AtlasReport> available) {}

    private final class StudyButton extends Button {
        private final Study study;

        private StudyButton(Study study) {
            super(left + 12, top + 83, SIDEBAR - 14, 22, title(study), button -> selected = study, DEFAULT_NARRATION);
            this.study = study;
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int x = getX();
            int y = getY();
            boolean focused = study == selected || isHoveredOrFocused();
            graphics.fill(x, y, x + getWidth(), y + getHeight(), focused ? 0xff403352 : 0xff2c253a);
            int color = study.completed().test(report) ? COMPLETE : ACCENT;
            if (focused) {
                graphics.fill(x, y, x + 2, y + getHeight(), color);
            }
            graphics.drawString(font, title(study), x + 7, y + 3, TEXT, false);
            graphics.drawString(font, status(study), x + 7, y + 12, study.completed().test(report) ? COMPLETE : MUTED, false);
        }
    }
}
