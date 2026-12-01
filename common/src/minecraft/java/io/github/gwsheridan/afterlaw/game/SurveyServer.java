package io.github.gwsheridan.afterlaw.game;

import io.github.gwsheridan.afterlaw.api.AfterlawApi;
import io.github.gwsheridan.afterlaw.foundation.FreeFall;
import io.github.gwsheridan.afterlaw.foundation.GravityResearch;
import io.github.gwsheridan.afterlaw.foundation.ObserverProgress;
import io.github.gwsheridan.afterlaw.foundation.ProbeLawEngine;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

public final class SurveyServer {
    private static final Map<MinecraftServer, SurveyServer> SERVERS = new ConcurrentHashMap<>();
    private static final String CRITERION = "survey";

    private final Map<UUID, Probe> probes = new HashMap<>();
    private final TimeTrials timeTrials = new TimeTrials();
    private final ProbeLawEngine laws;

    private SurveyServer(ProbeLawEngine laws) {
        this.laws = laws;
    }

    public static void start(MinecraftServer server) {
        AfterlawApi.finishRegistration();
        SERVERS.put(server, new SurveyServer(new ProbeLawEngine(AfterlawApi.probeLaws())));
    }

    public static void stop(MinecraftServer server) {
        SERVERS.remove(server);
    }

    public static boolean launch(ServerPlayer player, BiConsumer<ServerPlayer, SurveyReport> send) {
        SurveyServer survey = SERVERS.get(player.server);
        if (survey == null) {
            return false;
        }
        SurveyData data = SurveyData.get(player.server);
        if (data.readOnly()) {
            actionBar(player, "read_only");
            return false;
        }
        if (survey.probes.containsKey(player.getUUID())) {
            actionBar(player, "active");
            return false;
        }
        if (survey.probes.size() >= data.settings().concurrentProbes()) {
            actionBar(player, "busy");
            return false;
        }
        Vec3 eyes = player.getEyePosition();
        var direction = player.getDirection();
        Vec3 origin = eyes.add(direction.getStepX() * 1.25, 0, direction.getStepZ() * 1.25);
        ServerLevel level = player.serverLevel();
        if (!loaded(level, origin) || clip(level, eyes, origin).getType() != HitResult.Type.MISS) {
            actionBar(player, "obstructed");
            return false;
        }
        int limit = data.settings().maximumBlocks();
        int gravity = survey.laws.gravity(FoundationEnvironment.sample(player));
        survey.probes.put(player.getUUID(), new Probe(level, origin, limit * 1_000, gravity, send));
        actionBar(player, "released");
        return true;
    }

    public static void tick(MinecraftServer server) {
        SurveyServer survey = SERVERS.get(server);
        if (survey != null) {
            survey.probes.entrySet().removeIf(entry ->
                entry.getValue().advance(server.getPlayerList().getPlayer(entry.getKey())));
            survey.timeTrials.tick(server);
        }
    }

    static int startTimeTrial(ServerPlayer player) {
        var survey = SERVERS.get(player.server);
        return survey == null ? 0 : survey.timeTrials.start(player);
    }

    static void sendStatus(ServerPlayer player, SurveyData data, boolean field, BiConsumer<ServerPlayer, SurveyReport> send) {
        var progress = data.progress(player.getUUID());
        awardDiscoveries(player, progress);
        send.accept(player, new SurveyReport(0, 0, progress.samples(field), data.settings().maximumBlocks(), field));
    }

    private static void record(ServerPlayer player, int distance, int ticks, boolean field,
                               BiConsumer<ServerPlayer, SurveyReport> send) {
        SurveyData data = SurveyData.get(player.server);
        if (data.readOnly()) {
            actionBar(player, "read_only");
            return;
        }
        var progress = data.observe(player.getUUID(), distance, ticks, field);
        awardDiscoveries(player, progress);
        send.accept(player, new SurveyReport(distance, ticks, progress.samples(field), data.settings().maximumBlocks(), field));
    }

    static void awardDiscoveries(ServerPlayer player, ObserverProgress progress) {
        for (GravityResearch research : GravityResearch.values()) {
            if (research.completed(progress)) {
                award(player, research.advancement());
            }
        }
    }

    static void award(ServerPlayer player, String path) {
        AdvancementHolder advancement = player.server.getAdvancements().get(Afterlaw.id(path));
        if (advancement != null) {
            player.getAdvancements().award(advancement, CRITERION);
        }
    }

    private static void actionBar(ServerPlayer player, String message) {
        player.displayClientMessage(Component.translatable("message.afterlaw.survey." + message), true);
    }

    private static boolean loaded(ServerLevel level, Vec3 location) {
        BlockPos position = BlockPos.containing(location);
        return level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(position.getX()),
            SectionPos.blockToSectionCoord(position.getZ())) != null;
    }

    private static BlockHitResult clip(ServerLevel level, Vec3 from, Vec3 to) {
        return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY,
            CollisionContext.empty()));
    }

    private static final class Probe {
        private final ServerLevel level;
        private final Vec3 origin;
        private final int limit;
        private final int gravity;
        private final BiConsumer<ServerPlayer, SurveyReport> send;
        private FreeFall fall = FreeFall.RELEASED;

        private Probe(ServerLevel level, Vec3 origin, int limit, int gravity, BiConsumer<ServerPlayer, SurveyReport> send) {
            this.level = level;
            this.origin = origin;
            this.limit = limit;
            this.gravity = gravity;
            this.send = send;
        }

        private boolean advance(ServerPlayer player) {
            if (player == null || !player.isAlive() || player.serverLevel() != level) {
                return true;
            }
            if (!loaded(level, origin)) {
                actionBar(player, "unloaded");
                return true;
            }
            Vec3 from = origin.add(0, -fall.distance() / 1000.0, 0);
            fall = fall.step(limit, gravity);
            Vec3 to = origin.add(0, -fall.distance() / 1000.0, 0);
            var hit = clip(level, from, to);
            if (hit.getType() == HitResult.Type.BLOCK) {
                if (!level.getFluidState(hit.getBlockPos()).isEmpty()) {
                    actionBar(player, "wet");
                    return true;
                }
                Vec3 location = hit.getLocation();
                int distance = (int) Math.round((origin.y - location.y) * 1000);
                level.playSound(null, hit.getBlockPos(), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 0.6f, 0.9f);
                record(player, distance, fall.ticks(), gravity != ProbeLawEngine.BASE_GRAVITY, send);
                return true;
            }
            if (fall.distance() >= limit || fall.ticks() >= FreeFall.MAX_TICKS || to.y < level.getMinBuildHeight()) {
                actionBar(player, "no_impact");
                return true;
            }
            level.sendParticles(ParticleTypes.END_ROD, to.x, to.y, to.z, 1, 0, 0, 0, 0);
            return false;
        }
    }
}
