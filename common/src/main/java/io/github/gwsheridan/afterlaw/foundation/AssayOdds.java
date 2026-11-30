package io.github.gwsheridan.afterlaw.foundation;

public final class AssayOdds {
    public static final int OUTCOMES = 4;

    private AssayOdds() {}

    public static boolean yieldsFlint(int roll, boolean amplified) {
        if (roll < 0 || roll >= OUTCOMES) {
            throw new IllegalArgumentException("Gravel assay roll outside 0–3: " + roll);
        }
        return roll < (amplified ? 2 : 1);
    }
}
