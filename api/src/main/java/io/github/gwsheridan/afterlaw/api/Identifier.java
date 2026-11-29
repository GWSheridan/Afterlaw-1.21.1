package io.github.gwsheridan.afterlaw.api;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * A stable, explicitly namespaced identifier that does not depend on Minecraft mappings.
 *
 * @param namespace owning mod or data pack namespace
 * @param path entry path within the namespace
 */
public record Identifier(String namespace, String path) implements Comparable<Identifier> {
    private static final Pattern NAMESPACE = Pattern.compile("[a-z0-9_.-]{1,64}");
    private static final Pattern PATH = Pattern.compile("[a-z0-9_.-]+(?:/[a-z0-9_.-]+)*");

    /** Validates the namespace and path. Invalid identifiers throw {@link IllegalArgumentException}. */
    public Identifier {
        if (!NAMESPACE.matcher(namespace).matches() || path.length() > 192 || !PATH.matcher(path).matches()) {
            throw new IllegalArgumentException("Invalid AFTERLAW identifier " + namespace + ":" + path);
        }
    }

    /**
     * Parses an identifier with an explicit namespace.
     * @param value identifier in namespace:path form
     * @return the parsed identifier
     * @throws IllegalArgumentException if the identifier is malformed
     */
    public static Identifier parse(String value) {
        Objects.requireNonNull(value, "value");
        int separator = value.indexOf(':');
        if (separator < 0) {
            throw new IllegalArgumentException("Missing namespace in AFTERLAW identifier " + value);
        }
        return new Identifier(value.substring(0, separator), value.substring(separator + 1));
    }

    /** Returns the namespaced string representation used in configuration and saved data. */
    @Override
    public String toString() {
        return namespace + ":" + path;
    }

    /** {@inheritDoc} Compares namespace first, then path. */
    @Override
    public int compareTo(Identifier other) {
        int order = namespace.compareTo(other.namespace);
        return order == 0 ? path.compareTo(other.path) : order;
    }
}
