package io.github.gwsheridan.afterlaw.api;

/** Conditions sampled by the server when a Plumb Gauge test weight is released. */
public enum ProbeCondition {
    /** The player is standing on a block tagged {@code afterlaw:gravity_couplers}. */
    COUPLED,
    /** A face of the block underfoot touches a block tagged {@code afterlaw:gravity_power_sources}. */
    POWERED,
    /** The block beneath the platform is tagged {@code afterlaw:gravity_shields}. */
    GROUNDED
}
