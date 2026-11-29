package io.github.gwsheridan.afterlaw.foundation;

import io.github.gwsheridan.afterlaw.api.AfterlawApi;
import io.github.gwsheridan.afterlaw.api.Discipline;
import io.github.gwsheridan.afterlaw.api.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GravitySurveyTest {
    @Test
    void testWeightAcceleratesDeterministicallyAndStopsAtItsLimit() {
        assertEquals(new FreeFall(39, 39, 1), FreeFall.RELEASED.step(24_000));
        assertEquals(new FreeFall(116, 77, 2), FreeFall.RELEASED.step(24_000).step(24_000));
        var fullRange = fallTo(32_000);
        assertEquals(32_000, fullRange.distance());
        assertTrue(fullRange.ticks() < FreeFall.MAX_TICKS);
        assertSame(fullRange, fullRange.step(32_000));
        assertTrue(fallTo(8_000).ticks() > fallTo(4_000).ticks());
    }

    @Test
    void observerNeedsDifferentBandsAndRetainsTheFirstReadingInEachBand() {
        var initial = ObserverProgress.EMPTY;
        assertSame(initial, initial.observe(3_999, 15));
        var shortDrop = initial.observe(4_000, 15);
        assertFalse(shortDrop.complete());
        assertSame(shortDrop, shortDrop.observe(7_999, 21));
        assertEquals(new ObserverProgress(15, 22), shortDrop.observe(8_000, 22));
        assertTrue(shortDrop.observe(8_000, 22).complete());
        assertEquals(new ObserverProgress(15, 22), initial.observe(8_000, 22).observe(4_000, 15));
        assertThrows(IllegalArgumentException.class, () -> initial.observe(8_000, 0));
    }

    @Test
    void settingsKeepBothSurveyBandsReachableAndLimitServerWork() {
        assertEquals(new SurveySettings(24, 32), SurveySettings.DEFAULT);
        assertThrows(IllegalArgumentException.class, () -> new SurveySettings(7, 32));
        assertThrows(IllegalArgumentException.class, () -> new SurveySettings(33, 32));
        assertThrows(IllegalArgumentException.class, () -> new SurveySettings(24, 0));
        assertThrows(IllegalArgumentException.class, () -> new SurveySettings(24, 129));
    }

    @Test
    void registryUsesNamespacedIdentifiersAndClosesRegistrationBeforePlay() {
        var addon = new Discipline(Identifier.parse("example:tides"), "discipline.example.tides", 0x1188ff);
        assertTrue(AfterlawApi.discipline(AfterlawApi.GRAVITY).isPresent());
        assertThrows(IllegalArgumentException.class, () -> Identifier.parse("missing_namespace"));
        assertThrows(IllegalArgumentException.class, () -> Identifier.parse("Example:tides"));
        assertThrows(IllegalArgumentException.class, () ->
            AfterlawApi.registerDiscipline(new Discipline(Identifier.parse("afterlaw:custom"), "test", 0)));
        AfterlawApi.registerDiscipline(addon);
        assertEquals(addon, AfterlawApi.discipline(addon.id()).orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> AfterlawApi.registerDiscipline(addon));
        var snapshot = AfterlawApi.disciplines();
        assertEquals(addon, snapshot.getLast());
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        AfterlawApi.finishRegistration();
        AfterlawApi.finishRegistration();
        assertThrows(IllegalStateException.class, () -> AfterlawApi.registerDiscipline(addon));
    }

    private static FreeFall fallTo(int distance) {
        var fall = FreeFall.RELEASED;
        for (int i = 0; i < FreeFall.MAX_TICKS; i++) {
            fall = fall.step(distance);
        }
        return fall;
    }
}
