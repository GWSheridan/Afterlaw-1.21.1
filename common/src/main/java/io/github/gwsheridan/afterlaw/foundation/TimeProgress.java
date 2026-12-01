package io.github.gwsheridan.afterlaw.foundation;

public record TimeProgress(int normal, int accelerated, int slowed) {
    public static final int MAX_TRIAL_TICKS = 1_200;
    public static final TimeProgress EMPTY = new TimeProgress(0, 0, 0);

    public TimeProgress {
        validate(normal);
        validate(accelerated);
        validate(slowed);
    }

    private static void validate(int ticks) {
        if (ticks < 0 || ticks > MAX_TRIAL_TICKS) {
            throw new IllegalArgumentException("Invalid Time trial duration");
        }
    }

    public int ticks(ProcessRate rate) {
        return switch (rate) {
            case NORMAL -> normal;
            case ACCELERATED -> accelerated;
            case SLOWED -> slowed;
        };
    }

    public TimeProgress record(ProcessRate rate, int ticks) {
        if (ticks == 0) {
            throw new IllegalArgumentException("Time trial duration must be positive");
        }
        validate(ticks);
        if (ticks(rate) != 0) {
            return this;
        }
        return switch (rate) {
            case NORMAL -> new TimeProgress(ticks, accelerated, slowed);
            case ACCELERATED -> new TimeProgress(normal, ticks, slowed);
            case SLOWED -> new TimeProgress(normal, accelerated, ticks);
        };
    }
}
