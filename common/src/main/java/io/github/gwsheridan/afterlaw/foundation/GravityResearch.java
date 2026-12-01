package io.github.gwsheridan.afterlaw.foundation;

public enum GravityResearch {
    FIELD_NOTES("first_measurement", null),
    OBSERVER("observer", FIELD_NOTES),
    FIELD_CALIBRATION("field_calibration", OBSERVER),
    RESEARCHER("researcher", FIELD_CALIBRATION);

    private final String advancement;
    private final GravityResearch prerequisite;

    GravityResearch(String advancement, GravityResearch prerequisite) {
        this.advancement = advancement;
        this.prerequisite = prerequisite;
    }

    public String advancement() {
        return advancement;
    }

    public GravityResearch prerequisite() {
        return prerequisite;
    }

    public boolean completed(ObserverProgress progress) {
        return switch (this) {
            case FIELD_NOTES -> progress.baseline().recorded();
            case OBSERVER -> progress.baseline().complete();
            case FIELD_CALIBRATION -> progress.calibrated();
            case RESEARCHER -> progress.baseline().complete() && progress.field().complete();
        };
    }
}
