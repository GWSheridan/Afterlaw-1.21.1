package io.github.gwsheridan.afterlaw.game;

import com.mojang.logging.LogUtils;
import io.github.gwsheridan.afterlaw.foundation.ObserverProgress;
import io.github.gwsheridan.afterlaw.foundation.SurveySettings;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

final class SurveyData extends SavedData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SCHEMA = 2;
    private static final Factory<SurveyData> FACTORY = new Factory<>(SurveyData::new, SurveyData::load, null);

    private final Map<UUID, ObserverProgress> observers = new HashMap<>();
    private SurveySettings settings = SurveySettings.DEFAULT;
    private CompoundTag unreadable;

    static SurveyData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, "afterlaw_surveys");
    }

    private static SurveyData load(CompoundTag tag, HolderLookup.Provider registries) {
        SurveyData data = new SurveyData();
        try {
            int version = tag.contains("schema") ? integer(tag, "schema") : 0;
            if (version < 0 || version > SCHEMA) {
                throw new IllegalArgumentException("Unsupported survey schema " + version);
            }
            if (version >= 1) {
                data.settings = new SurveySettings(integer(tag, "range"), integer(tag, "concurrent"));
            }
            data.readObservers(compound(tag, "observers"), version);
            if (version < SCHEMA) {
                data.setDirty();
            }
        } catch (IllegalArgumentException exception) {
            LOGGER.error("AFTERLAW survey data is read-only: {}", exception.getMessage());
            data.unreadable = tag.copy();
        }
        return data;
    }

    private void readObservers(CompoundTag players, int version) {
        for (String id : players.getAllKeys()) {
            CompoundTag samples = compound(players, id);
            var baseline = new ObserverProgress.Samples(integer(samples, "near"), integer(samples, "far"));
            var field = version >= 2
                ? new ObserverProgress.Samples(integer(samples, "field_near"), integer(samples, "field_far"))
                : ObserverProgress.Samples.EMPTY;
            observers.put(UUID.fromString(id), new ObserverProgress(baseline, field));
        }
    }

    private static int integer(CompoundTag tag, String key) {
        if (!tag.contains(key, Tag.TAG_INT)) {
            throw new IllegalArgumentException("Survey data field " + key + " must be an integer");
        }
        return tag.getInt(key);
    }

    private static CompoundTag compound(CompoundTag tag, String key) {
        if (!tag.contains(key, Tag.TAG_COMPOUND)) {
            throw new IllegalArgumentException("Survey data field " + key + " must be a compound");
        }
        return tag.getCompound(key);
    }

    boolean readOnly() {
        return unreadable != null;
    }

    SurveySettings settings() {
        return settings;
    }

    void configure(SurveySettings value) {
        if (readOnly()) {
            throw new IllegalStateException("Survey data is read-only");
        }
        settings = value;
        setDirty();
    }

    ObserverProgress progress(UUID player) {
        return observers.getOrDefault(player, ObserverProgress.EMPTY);
    }

    ObserverProgress observe(UUID player, int distance, int ticks, boolean field) {
        if (readOnly()) {
            throw new IllegalStateException("Survey data is read-only");
        }
        ObserverProgress before = progress(player);
        ObserverProgress after = before.observe(distance, ticks, field);
        if (after != before) {
            observers.put(player, after);
            setDirty();
        }
        return after;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        if (readOnly()) {
            return unreadable.copy();
        }
        tag.putInt("schema", SCHEMA);
        tag.putInt("range", settings.maximumBlocks());
        tag.putInt("concurrent", settings.concurrentProbes());
        CompoundTag players = new CompoundTag();
        observers.forEach((id, samples) -> {
            CompoundTag entry = new CompoundTag();
            entry.putInt("near", samples.baseline().nearTicks());
            entry.putInt("far", samples.baseline().farTicks());
            entry.putInt("field_near", samples.field().nearTicks());
            entry.putInt("field_far", samples.field().farTicks());
            players.put(id.toString(), entry);
        });
        tag.put("observers", players);
        return tag;
    }
}
