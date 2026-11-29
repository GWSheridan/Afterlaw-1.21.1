package io.github.gwsheridan.afterlaw.foundation;

public record SurveySettings(int maximumBlocks, int concurrentProbes) {
    public static final int MINIMUM_RANGE = 12;
    public static final int MAXIMUM_RANGE = 32;
    public static final int MAXIMUM_PROBES = 128;
    public static final SurveySettings DEFAULT = new SurveySettings(24, 32);

    public SurveySettings {
        if (maximumBlocks < MINIMUM_RANGE || maximumBlocks > MAXIMUM_RANGE
            || concurrentProbes < 1 || concurrentProbes > MAXIMUM_PROBES) {
            throw new IllegalArgumentException("Gravity survey settings are outside the supported limits");
        }
    }
}
