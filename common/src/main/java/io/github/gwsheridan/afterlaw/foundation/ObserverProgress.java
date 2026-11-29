package io.github.gwsheridan.afterlaw.foundation;

public record ObserverProgress(Samples baseline, Samples field) {
    public static final ObserverProgress EMPTY = new ObserverProgress(Samples.EMPTY, Samples.EMPTY);
    public static final int NEAR_DISTANCE = 4_000;
    public static final int FAR_DISTANCE = 8_000;

    public Samples samples(boolean altered) {
        return altered ? field : baseline;
    }

    public ObserverProgress observe(int distance, int ticks, boolean altered) {
        Samples before = samples(altered);
        Samples after = before.observe(distance, ticks);
        if (after == before) {
            return this;
        }
        return altered ? new ObserverProgress(baseline, after) : new ObserverProgress(after, field);
    }

    public boolean calibrated() {
        return baseline.complete() && field.recorded();
    }

    public record Samples(int nearTicks, int farTicks) {
        public static final Samples EMPTY = new Samples(0, 0);

        public Samples {
            if (nearTicks < 0 || nearTicks > FreeFall.MAX_TICKS || farTicks < 0 || farTicks > FreeFall.MAX_TICKS) {
                throw new IllegalArgumentException("Invalid gravity survey time");
            }
        }

        private Samples observe(int distance, int ticks) {
            if (ticks < 1 || ticks > FreeFall.MAX_TICKS) {
                throw new IllegalArgumentException("Invalid gravity measurement time");
            }
            if (distance >= FAR_DISTANCE && farTicks == 0) {
                return new Samples(nearTicks, ticks);
            }
            if (distance >= NEAR_DISTANCE && distance < FAR_DISTANCE && nearTicks == 0) {
                return new Samples(ticks, farTicks);
            }
            return this;
        }

        public boolean recorded() {
            return nearTicks > 0 || farTicks > 0;
        }

        public boolean complete() {
            return nearTicks > 0 && farTicks > 0;
        }
    }
}
