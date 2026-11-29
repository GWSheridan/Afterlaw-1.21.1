package io.github.gwsheridan.afterlaw.foundation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProcessRateTest {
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
