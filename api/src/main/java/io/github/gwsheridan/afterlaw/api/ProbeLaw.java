package io.github.gwsheridan.afterlaw.api;

import java.util.Objects;
import java.util.Set;

/**
 * A declarative gravity rule for an AFTERLAW test weight. Matching rules add
 * their shifts together at release. The engine caps final gravity and the
 * result applies for that drop.
 *
 * @param id unique identifier in the contributing mod's namespace
 * @param discipline discipline responsible for the rule
 * @param required conditions that must all be present, including a coupled platform
 * @param excluded conditions that must all be absent
 * @param gravityShift nonzero change of at most 40 thousandths of a block per tick squared
 */
public record ProbeLaw(Identifier id, Identifier discipline, Set<ProbeCondition> required,
                       Set<ProbeCondition> excluded, int gravityShift) {
    /** Validates the shift and copies the condition sets so the rule is immutable. */
    public ProbeLaw {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(discipline, "discipline");
        required = Set.copyOf(required);
        excluded = Set.copyOf(excluded);
        if (gravityShift == 0 || gravityShift < -40 || gravityShift > 40) {
            throw new IllegalArgumentException("Invalid probe gravity shift for " + id);
        }
        if (!required.contains(ProbeCondition.COUPLED)) {
            throw new IllegalArgumentException("A probe law must require a coupled platform: " + id);
        }
        if (required.stream().anyMatch(excluded::contains)) {
            throw new IllegalArgumentException("Conflicting probe law conditions for " + id);
        }
    }
}
