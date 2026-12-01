package io.github.gwsheridan.afterlaw.foundation;

import io.github.gwsheridan.afterlaw.api.AfterlawApi;
import io.github.gwsheridan.afterlaw.api.Discipline;
import io.github.gwsheridan.afterlaw.api.Identifier;
import io.github.gwsheridan.afterlaw.api.ProbeCondition;
import io.github.gwsheridan.afterlaw.api.ProbeLaw;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GravitySurveyTest {
    @Test
    void testWeightAcceleratesDeterministicallyAndStopsAtItsLimit() {
        int gravity = ProbeLawEngine.BASE_GRAVITY;
        assertEquals(new FreeFall(39, 39, 1), FreeFall.RELEASED.step(24_000, gravity));
        assertEquals(new FreeFall(116, 77, 2), FreeFall.RELEASED.step(24_000, gravity).step(24_000, gravity));
        var fullRange = fallTo(32_000, gravity);
        assertEquals(32_000, fullRange.distance());
        assertTrue(fullRange.ticks() < FreeFall.MAX_TICKS);
        assertSame(fullRange, fullRange.step(32_000, gravity));
        assertTrue(fallTo(8_000, gravity).ticks() > fallTo(4_000, gravity).ticks());
        assertEquals(16, fallTo(4_620, gravity).ticks());
        assertEquals(24, fallTo(4_620, ProbeLawEngine.MIN_GRAVITY).ticks());
        assertEquals(32_000, fallTo(32_000, ProbeLawEngine.MIN_GRAVITY).distance());
    }

    @Test
    void observerNeedsDifferentBandsAndRetainsTheFirstReadingInEachBand() {
        var initial = ObserverProgress.EMPTY;
        assertSame(initial, initial.observe(3_999, 15, false));
        var shortDrop = initial.observe(4_000, 15, false);
        assertFalse(shortDrop.baseline().complete());
        assertSame(shortDrop, shortDrop.observe(7_999, 21, false));
        assertEquals(new ObserverProgress.Samples(15, 22), shortDrop.observe(8_000, 22, false).baseline());
        assertTrue(shortDrop.observe(8_000, 22, false).baseline().complete());
        assertEquals(new ObserverProgress.Samples(15, 22),
            initial.observe(8_000, 22, false).observe(4_000, 15, false).baseline());
        assertThrows(IllegalArgumentException.class, () -> initial.observe(8_000, 0, false));
    }

    @Test
    void fieldMeasurementsDoNotReplaceBaselineAndRequireObserverForCalibration() {
        var field = ObserverProgress.EMPTY.observe(4_620, 24, true);
        assertEquals(new ObserverProgress.Samples(24, 0), field.field());
        assertEquals(ObserverProgress.Samples.EMPTY, field.baseline());
        assertFalse(field.calibrated());
        var calibrated = field.observe(4_620, 16, false).observe(10_620, 25, false);
        assertTrue(calibrated.calibrated());
        assertSame(calibrated, calibrated.observe(4_620, 30, true));
        assertEquals(new ObserverProgress.Samples(24, 37), calibrated.observe(10_620, 37, true).field());
    }

    @Test
    void researcherRequiresBothBandsInBothConditions() {
        var shortDrop = ObserverProgress.EMPTY.observe(4_620, 16, false);
        assertTrue(GravityResearch.FIELD_NOTES.completed(shortDrop));
        assertFalse(GravityResearch.OBSERVER.completed(shortDrop));
        var baseline = shortDrop.observe(10_620, 25, false);
        assertTrue(GravityResearch.OBSERVER.completed(baseline));
        assertFalse(GravityResearch.FIELD_CALIBRATION.completed(baseline));
        var calibrated = baseline.observe(4_620, 24, true);
        assertTrue(GravityResearch.FIELD_CALIBRATION.completed(calibrated));
        assertFalse(GravityResearch.RESEARCHER.completed(calibrated));
        assertTrue(GravityResearch.RESEARCHER.completed(calibrated.observe(10_620, 37, true)));
        var fieldFirst = ObserverProgress.EMPTY.observe(4_620, 24, true).observe(10_620, 37, true);
        assertFalse(GravityResearch.RESEARCHER.completed(fieldFirst));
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
        assertTrue(AfterlawApi.discipline(AfterlawApi.TIME).isPresent());
        assertTrue(AfterlawApi.discipline(AfterlawApi.THERMODYNAMICS).isPresent());
        assertTrue(AfterlawApi.discipline(AfterlawApi.MATTER).isPresent());
        assertTrue(AfterlawApi.discipline(AfterlawApi.ENERGY).isPresent());
        assertTrue(AfterlawApi.discipline(AfterlawApi.LIFE).isPresent());
        assertTrue(AfterlawApi.discipline(AfterlawApi.SPACE).isPresent());
        assertTrue(AfterlawApi.discipline(AfterlawApi.PROBABILITY).isPresent());
        assertTrue(AfterlawApi.discipline(AfterlawApi.RESONANCE).isPresent());
        assertTrue(AfterlawApi.discipline(AfterlawApi.LIGHT).isPresent());
        assertTrue(AfterlawApi.discipline(AfterlawApi.ENTROPY).isPresent());
        assertTrue(AfterlawApi.discipline(AfterlawApi.CAUSALITY).isPresent());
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
        var law = new ProbeLaw(Identifier.parse("example:tide_probe"), addon.id(), Set.of(ProbeCondition.COUPLED),
            Set.of(), 10);
        var unknown = new ProbeLaw(Identifier.parse("example:unknown"), Identifier.parse("example:unknown"),
            Set.of(ProbeCondition.COUPLED), Set.of(), 10);
        assertThrows(IllegalArgumentException.class, () -> AfterlawApi.registerProbeLaw(unknown));
        AfterlawApi.registerProbeLaw(law);
        assertTrue(AfterlawApi.probeLaws().contains(law));
        assertThrows(IllegalArgumentException.class, () -> AfterlawApi.registerProbeLaw(law));
        for (int i = AfterlawApi.probeLaws().size(); i < AfterlawApi.MAX_PROBE_LAWS; i++) {
            AfterlawApi.registerProbeLaw(new ProbeLaw(Identifier.parse("example:probe_" + i), addon.id(),
                Set.of(ProbeCondition.COUPLED), Set.of(), 1));
        }
        var extra = new ProbeLaw(Identifier.parse("example:extra_probe"), addon.id(), law.required(), Set.of(), 1);
        assertThrows(IllegalStateException.class, () -> AfterlawApi.registerProbeLaw(extra));
        AfterlawApi.finishRegistration();
        AfterlawApi.finishRegistration();
        assertThrows(IllegalStateException.class, () -> AfterlawApi.registerDiscipline(addon));
        assertThrows(IllegalStateException.class, () -> AfterlawApi.registerProbeLaw(extra));
    }

    private static FreeFall fallTo(int distance, int gravity) {
        var fall = FreeFall.RELEASED;
        for (int i = 0; i < FreeFall.MAX_TICKS; i++) {
            fall = fall.step(distance, gravity);
        }
        return fall;
    }
}
