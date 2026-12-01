package io.github.gwsheridan.afterlaw.game;

import com.mojang.logging.LogUtils;
import io.github.gwsheridan.afterlaw.foundation.ProcessRate;
import io.github.gwsheridan.afterlaw.foundation.TimeProgress;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

final class TimeResearchData extends SavedData {
    private static final int SCHEMA = 1;
    private static final Factory<TimeResearchData> FACTORY = new Factory<>(
        TimeResearchData::new, TimeResearchData::load, null);
    private final Map<UUID, TimeProgress> players = new HashMap<>();
    private CompoundTag unreadable;

    static TimeResearchData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, "afterlaw_time_research");
    }

    private static TimeResearchData load(CompoundTag tag, HolderLookup.Provider registries) {
        var data = new TimeResearchData();
        try {
            if (integer(tag, "schema") != SCHEMA || !tag.contains("players", Tag.TAG_COMPOUND)) {
                throw new IllegalArgumentException("Unsupported Time research schema");
            }
            var players = tag.getCompound("players");
            for (String id : players.getAllKeys()) {
                if (!players.contains(id, Tag.TAG_COMPOUND)) {
                    throw new IllegalArgumentException("Invalid Time research entry");
                }
                var entry = players.getCompound(id);
                data.players.put(UUID.fromString(id), new TimeProgress(integer(entry, "normal"),
                    integer(entry, "accelerated"), integer(entry, "slowed")));
            }
        } catch (IllegalArgumentException exception) {
            LogUtils.getLogger().error("AFTERLAW Time research data is read-only: {}", exception.getMessage());
            data.unreadable = tag.copy();
        }
        return data;
    }

    private static int integer(CompoundTag tag, String key) {
        if (!tag.contains(key, Tag.TAG_INT)) {
            throw new IllegalArgumentException("Time research field " + key + " must be an integer");
        }
        return tag.getInt(key);
    }

    boolean readOnly() {
        return unreadable != null;
    }

    TimeProgress progress(UUID player) {
        return readOnly() ? TimeProgress.EMPTY : players.getOrDefault(player, TimeProgress.EMPTY);
    }

    TimeProgress record(UUID player, ProcessRate rate, int ticks) {
        if (readOnly()) {
            throw new IllegalStateException("Time research data is read-only");
        }
        var before = progress(player);
        var after = before.record(rate, ticks);
        if (after != before) {
            players.put(player, after);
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
        var entries = new CompoundTag();
        players.forEach((id, progress) -> {
            var entry = new CompoundTag();
            entry.putInt("normal", progress.normal());
            entry.putInt("accelerated", progress.accelerated());
            entry.putInt("slowed", progress.slowed());
            entries.put(id.toString(), entry);
        });
        tag.put("players", entries);
        return tag;
    }
}
