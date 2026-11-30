package io.github.gwsheridan.afterlaw.foundation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EnergyStorageTest {
    @Test
    void boundsRestoredAndGeneratedChargeAndMapsComparatorSignal() {
        var cell = new EnergyStorage();
        cell.restore(-15);
        cell.generate(-1);
        assertEquals(0, cell.charge());
        assertEquals(0, cell.comparatorSignal());
        cell.generate(128);
        assertEquals(8, cell.comparatorSignal());
        cell.generate(Integer.MAX_VALUE);
        assertEquals(256, cell.charge());
        assertEquals(15, cell.comparatorSignal());
        cell.restore(Integer.MAX_VALUE);
        assertEquals(256, cell.charge());
    }

    @Test
    void conservesChargeAndOnlyTransfersWhatFits() {
        var source = new EnergyStorage();
        var target = new EnergyStorage();
        source.generate(20);
        target.generate(245);
        assertEquals(8, source.transferTo(target, 20));
        assertEquals(3, source.transferTo(target, 40));
        assertEquals(0, source.transferTo(target, 60));
        assertEquals(9, source.charge());
        assertEquals(256, target.charge());
        assertEquals(0, source.transferTo(source, 80));
        assertEquals(9, source.charge());
    }

    @Test
    void transfersStoredChargeAndKeepsNewReceiptsUntilTheNextPulse() {
        var first = new EnergyStorage();
        var middle = new EnergyStorage();
        var last = new EnergyStorage();
        first.generate(24);
        middle.generate(3);
        first.transferTo(middle, 20);
        assertEquals(3, middle.transferTo(last, 20));
        assertEquals(0, middle.transferTo(last, 20));
        assertEquals(8, middle.transferTo(last, 40));
        assertEquals(0, middle.charge());
        assertEquals(11, last.charge());
    }
}
