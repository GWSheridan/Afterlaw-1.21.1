package io.github.gwsheridan.afterlaw.foundation;

/**
 * A dry test mass with fixed-point gravity and drag. Distances are measured in
 * thousandths of a block. The server supplies collisions separately.
 */
public record FreeFall(int distance, int speed, int ticks) {
    public static final FreeFall RELEASED = new FreeFall(0, 0, 0);
    public static final int MAX_TICKS = 80;

    public FreeFall step(int limit, int gravity) {
        if (ticks >= MAX_TICKS || distance >= limit) {
            return this;
        }
        int velocity = (speed + gravity) * 98 / 100;
        return new FreeFall(Math.min(limit, distance + velocity), velocity, ticks + 1);
    }
}
