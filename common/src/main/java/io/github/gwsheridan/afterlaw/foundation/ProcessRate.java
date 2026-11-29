package io.github.gwsheridan.afterlaw.foundation;

/** Bounded local machine updates, measured against the existing world clock. */
public enum ProcessRate {
    NORMAL,
    ACCELERATED,
    SLOWED;

    public static ProcessRate fromEmitters(boolean accelerator, boolean retarder) {
        if (accelerator == retarder) {
            return NORMAL;
        }
        return accelerator ? ACCELERATED : SLOWED;
    }

    public int updates(long gameTime) {
        return switch (this) {
            case NORMAL -> 1;
            case ACCELERATED -> 2;
            case SLOWED -> (gameTime & 1) == 0 ? 1 : 0;
        };
    }
}
