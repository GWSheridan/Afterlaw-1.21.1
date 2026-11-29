package io.github.gwsheridan.afterlaw.foundation;

public record ObserverProgress(int nearTicks, int farTicks) {
    public static final ObserverProgress EMPTY = new ObserverProgress(0, 0);
    public static final int NEAR_DISTANCE = 4_000;
    public static final int FAR_DISTANCE = 8_000;

    public ObserverProgress {
        if (nearTicks < 0 || nearTicks > FreeFall.MAX_TICKS || farTicks < 0 || farTicks > FreeFall.MAX_TICKS) {
            throw new IllegalArgumentException("Invalid gravity survey time");
        }
    }

    public ObserverProgress observe(int distance, int ticks) {
        if (ticks < 1 || ticks > FreeFall.MAX_TICKS) {
            throw new IllegalArgumentException("Invalid gravity measurement time");
        }
        if (distance >= FAR_DISTANCE && farTicks == 0) {
            return new ObserverProgress(nearTicks, ticks);
        }
        if (distance >= NEAR_DISTANCE && distance < FAR_DISTANCE && nearTicks == 0) {
            return new ObserverProgress(ticks, farTicks);
        }
        return this;
    }

    public boolean complete() {
        return nearTicks > 0 && farTicks > 0;
    }
}
