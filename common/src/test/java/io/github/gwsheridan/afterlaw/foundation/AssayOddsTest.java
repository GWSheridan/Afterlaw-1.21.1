package io.github.gwsheridan.afterlaw.foundation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AssayOddsTest {
    @Test
    void oneOfFourRollsProducesFlintAndAmplificationAddsOneOutcome() {
        for (int roll = 0; roll < AssayOdds.OUTCOMES; roll++) {
            assertEquals(roll == 0, AssayOdds.yieldsFlint(roll, false));
            assertEquals(roll == 0 || roll == 1, AssayOdds.yieldsFlint(roll, true));
        }
    }

    @Test
    void rejectsRollsOutsideTheSupportedRange() {
        assertThrows(IllegalArgumentException.class, () -> AssayOdds.yieldsFlint(-1, false));
        assertThrows(IllegalArgumentException.class, () -> AssayOdds.yieldsFlint(AssayOdds.OUTCOMES, true));
    }
}
