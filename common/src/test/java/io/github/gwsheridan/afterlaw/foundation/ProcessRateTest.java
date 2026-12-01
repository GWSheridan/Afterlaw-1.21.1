package io.github.gwsheridan.afterlaw.foundation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProcessRateTest {
    @Test
    void timeResearchPreservesFirstReadingsAndSupportsEitherFieldTrialOrder() {
        var slowed = TimeProgress.EMPTY.record(ProcessRate.SLOWED, 399);
        assertFalse(TimeResearch.DILATION.completed(slowed));
        var compared = slowed.record(ProcessRate.NORMAL, 200);
        assertTrue(TimeResearch.DILATION.completed(compared));
        assertTrue(TimeResearch.ACCELERATION.available(compared));
        assertFalse(TimeResearch.TIMEKEEPER.completed(compared));
        assertTrue(TimeResearch.TIMEKEEPER.completed(compared.record(ProcessRate.ACCELERATED, 100)));
        assertSame(compared, compared.record(ProcessRate.SLOWED, 401));
        assertThrows(IllegalArgumentException.class, () -> compared.record(ProcessRate.NORMAL, 0));
    }
    @Test
    void emittersSelectRateAndOpposingEmittersCancel() {
        assertEquals(ProcessRate.NORMAL, ProcessRate.fromEmitters(false, false));
        assertEquals(ProcessRate.ACCELERATED, ProcessRate.fromEmitters(true, false));
        assertEquals(ProcessRate.SLOWED, ProcessRate.fromEmitters(false, true));
        assertEquals(ProcessRate.NORMAL, ProcessRate.fromEmitters(true, true));
    }

    @Test
    void cadenceUsesOnlyTheWorldClockIncludingOddStartsAndLargeTickCounts() {
        for (long start : new long[]{0, 1, Long.MAX_VALUE - 40}) {
            int normal = 0;
            int fast = 0;
            int slow = 0;
            for (long tick = start; tick < start + 40; tick++) {
                normal += ProcessRate.NORMAL.updates(tick);
                fast += ProcessRate.ACCELERATED.updates(tick);
                slow += ProcessRate.SLOWED.updates(tick);
            }
            assertEquals(40, normal);
            assertEquals(80, fast);
            assertEquals(20, slow);
        }
    }
}
