package io.github.gwsheridan.afterlaw.foundation;

import io.github.gwsheridan.afterlaw.api.AfterlawApi;
import io.github.gwsheridan.afterlaw.api.ProbeCondition;
import io.github.gwsheridan.afterlaw.api.ProbeLaw;

import java.util.Collections;
import java.util.List;
import java.util.Set;

public final class ProbeLawEngine {
    public static final int BASE_GRAVITY = 40;
    public static final int MIN_GRAVITY = 20;
    public static final int MAX_GRAVITY = 80;

    private final List<ProbeLaw> rules;

    public ProbeLawEngine(List<ProbeLaw> rules) {
        if (rules.size() > AfterlawApi.MAX_PROBE_LAWS) {
            throw new IllegalArgumentException("Too many probe laws");
        }
        this.rules = List.copyOf(rules);
    }

    public int gravity(Set<ProbeCondition> conditions) {
        int gravity = BASE_GRAVITY;
        for (ProbeLaw rule : rules) {
            if (conditions.containsAll(rule.required()) && Collections.disjoint(conditions, rule.excluded())) {
                gravity += rule.gravityShift();
            }
        }
        return Math.clamp(gravity, MIN_GRAVITY, MAX_GRAVITY);
    }
}
