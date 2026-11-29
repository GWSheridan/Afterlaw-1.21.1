package io.github.gwsheridan.afterlaw.api;

import java.util.Objects;

/**
 * The identity and presentation metadata of a Foundation discipline.
 *
 * @param id stable namespaced registry identifier
 * @param nameKey Minecraft translation key for the discipline name
 * @param colorRgb 24-bit RGB accent color without alpha
 */
public record Discipline(Identifier id, String nameKey, int colorRgb) {
    /** Validates the identifier, translation key and accent color. */
    public Discipline {
        Objects.requireNonNull(id, "id");
        if (nameKey.isBlank() || nameKey.length() > 256) {
            throw new IllegalArgumentException("Discipline translation key must contain 1–256 characters");
        }
        if (colorRgb < 0 || colorRgb > 0xffffff) {
            throw new IllegalArgumentException("Discipline color must be a 24-bit RGB value");
        }
    }
}
