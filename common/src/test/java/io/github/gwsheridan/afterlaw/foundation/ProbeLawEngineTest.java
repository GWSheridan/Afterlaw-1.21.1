package io.github.gwsheridan.afterlaw.foundation;

import io.github.gwsheridan.afterlaw.api.AfterlawApi;
import io.github.gwsheridan.afterlaw.api.Identifier;
import io.github.gwsheridan.afterlaw.api.ProbeCondition;
import io.github.gwsheridan.afterlaw.api.ProbeLaw;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static io.github.gwsheridan.afterlaw.api.ProbeCondition.*;
import static org.junit.jupiter.api.Assertions.*;

class ProbeLawEngineTest {
    private static final Set<ProbeCondition> POWERED_PLATFORM = Set.of(COUPLED, POWERED);

    @Test
    void amethystLawRequiresPowerAndAnUngroundedPlatform() {
        var amethyst = AfterlawApi.probeLaws().stream()
            .filter(rule -> rule.id().equals(Identifier.parse("afterlaw:amethyst_field"))).findFirst().orElseThrow();
        var engine = new ProbeLawEngine(List.of(amethyst));
        assertEquals(40, engine.gravity(Set.of()));
        assertEquals(40, engine.gravity(Set.of(COUPLED)));
        assertEquals(40, engine.gravity(Set.of(POWERED)));
        assertEquals(40, engine.gravity(Set.of(COUPLED, POWERED, GROUNDED)));
        assertEquals(20, engine.gravity(POWERED_PLATFORM));
    }

    @Test
    void ruleCompositionIsOrderIndependentAndClampsTheFinalChange() {
        var increase = law("increase", Set.of(COUPLED), Set.of(), 40);
        var increaseMore = law("increase_more", Set.of(COUPLED), Set.of(), 35);
        var decrease = law("decrease", Set.of(COUPLED), Set.of(), -40);
        assertEquals(75, new ProbeLawEngine(List.of(increase, increaseMore, decrease)).gravity(POWERED_PLATFORM));
        assertEquals(75, new ProbeLawEngine(List.of(decrease, increaseMore, increase)).gravity(POWERED_PLATFORM));
        assertEquals(80, new ProbeLawEngine(List.of(increase, increaseMore)).gravity(POWERED_PLATFORM));
        assertEquals(20, new ProbeLawEngine(List.of(decrease)).gravity(POWERED_PLATFORM));
        assertThrows(IllegalArgumentException.class,
            () -> new ProbeLawEngine(Collections.nCopies(AfterlawApi.MAX_PROBE_LAWS + 1, decrease)));
    }

    @Test
    void declarationsRejectGlobalRulesContradictionsAndInvalidShifts() {
        assertThrows(IllegalArgumentException.class, () -> law("global", Set.of(), Set.of(), 20));
        assertThrows(IllegalArgumentException.class, () -> law("contradiction", Set.of(COUPLED), Set.of(COUPLED), 20));
        assertThrows(IllegalArgumentException.class, () -> law("zero", Set.of(COUPLED), Set.of(), 0));
        assertThrows(IllegalArgumentException.class, () -> law("excess", Set.of(COUPLED), Set.of(), 41));
    }

    private static ProbeLaw law(String path, Set<ProbeCondition> required, Set<ProbeCondition> excluded, int shift) {
        return new ProbeLaw(new Identifier("test", path), AfterlawApi.GRAVITY, required, excluded, shift);
    }
}
