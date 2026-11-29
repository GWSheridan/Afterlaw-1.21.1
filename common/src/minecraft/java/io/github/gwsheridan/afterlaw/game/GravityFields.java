package io.github.gwsheridan.afterlaw.game;

import io.github.gwsheridan.afterlaw.api.AfterlawApi;
import io.github.gwsheridan.afterlaw.api.Identifier;
import io.github.gwsheridan.afterlaw.api.ProbeCondition;
import io.github.gwsheridan.afterlaw.foundation.ProbeLawEngine;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Set;

public final class GravityFields {
    private static final int HEIGHT = 8;
    private static final Identifier AMETHYST_FIELD = new Identifier(Afterlaw.ID, "amethyst_field");
    private static final ProbeLawEngine WORLD_LAWS = new ProbeLawEngine(List.of(
        AfterlawApi.probeLaws().stream().filter(law -> law.id().equals(AMETHYST_FIELD)).findFirst().orElseThrow()));
    private static final AttributeModifier FIELD_MODIFIER = new AttributeModifier(
        Afterlaw.id("gravity_field"),
        scale(WORLD_LAWS.gravity(Set.of(ProbeCondition.COUPLED, ProbeCondition.POWERED))) - 1.0,
        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    private GravityFields() {}

    public static void updateLiving(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel)) {
            return;
        }
        var gravity = entity.getAttribute(Attributes.GRAVITY);
        if (gravity == null) {
            return;
        }
        boolean inField = entity.isAlive() && !entity.isNoGravity() && !entity.isSpectator() && !entity.isPassenger()
            && !entity.isFallFlying() && !entity.isInWaterOrBubble() && !entity.isInLava()
            && !(entity instanceof Player player && player.getAbilities().flying)
            && gravityAt(entity) != ProbeLawEngine.BASE_GRAVITY;
        boolean applied = gravity.getModifier(FIELD_MODIFIER.id()) != null;
        if (inField && !applied) {
            gravity.addTransientModifier(FIELD_MODIFIER);
        } else if (!inField && applied) {
            gravity.removeModifier(FIELD_MODIFIER.id());
        }
    }

    public static double itemGravity(Entity entity, double originalGravity) {
        return originalGravity * scale(gravityAt(entity));
    }

    private static int gravityAt(Entity entity) {
        var conditions = FoundationEnvironment.sampleColumn(entity.level(), entity.blockPosition(), HEIGHT);
        return WORLD_LAWS.gravity(conditions);
    }

    private static double scale(int gravity) {
        return (double) gravity / ProbeLawEngine.BASE_GRAVITY;
    }
}
