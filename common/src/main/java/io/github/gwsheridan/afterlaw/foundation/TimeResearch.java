package io.github.gwsheridan.afterlaw.foundation;

public enum TimeResearch {
    BASELINE("furnace_baseline"),
    ACCELERATION("time_acceleration"),
    DILATION("time_dilation"),
    TIMEKEEPER("timekeeper");

    private final String advancement;

    TimeResearch(String advancement) {
        this.advancement = advancement;
    }

    public String advancement() {
        return advancement;
    }

    public boolean available(TimeProgress progress) {
        return switch (this) {
            case BASELINE -> true;
            case ACCELERATION, DILATION -> BASELINE.completed(progress);
            case TIMEKEEPER -> ACCELERATION.completed(progress) && DILATION.completed(progress);
        };
    }

    public boolean completed(TimeProgress progress) {
        return available(progress) && switch (this) {
            case BASELINE -> progress.normal() > 0;
            case ACCELERATION -> progress.accelerated() > 0;
            case DILATION -> progress.slowed() > 0;
            case TIMEKEEPER -> true;
        };
    }
}
