package io.github.gwsheridan.afterlaw.game;

import net.minecraft.resources.ResourceLocation;

public final class Afterlaw {
    public static final String ID = "afterlaw";
    public static final int PROTOCOL = 2;
    public static final ResourceLocation PLUMB_GAUGE = id("plumb_gauge");

    private Afterlaw() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
}
