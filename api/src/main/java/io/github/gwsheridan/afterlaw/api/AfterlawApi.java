package io.github.gwsheridan.afterlaw.api;

import java.util.List;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

/**
 * The loader-independent entry point to the AFTERLAW Developer API.
 * Registry operations are thread-safe during mod initialization. Entries become
 * permanent for the process once a server first starts.
 */
public final class AfterlawApi {
    /** Semantic version of the Developer API. */
    public static final String VERSION = "0.1.0";
    /** Identifier for the built-in Gravity discipline. */
    public static final Identifier GRAVITY = Identifier.parse("afterlaw:gravity");

    private static final NavigableMap<Identifier, Discipline> DISCIPLINES = new TreeMap<>();
    private static boolean registrationClosed;

    static {
        DISCIPLINES.put(GRAVITY, new Discipline(GRAVITY, "discipline.afterlaw.gravity", 0x9565ec));
    }

    private AfterlawApi() {}

    /**
     * Registers discipline metadata from a mod's common initialization entry point,
     * on both physical sides, before any world is opened.
     * @param discipline immutable definition using the contributing mod's namespace
     * @throws IllegalArgumentException if the namespace is reserved or the ID is already registered
     * @throws IllegalStateException if registration has already closed
     */
    public static synchronized void registerDiscipline(Discipline discipline) {
        Objects.requireNonNull(discipline, "discipline");
        if (registrationClosed) {
            throw new IllegalStateException("AFTERLAW discipline registration has closed");
        }
        Identifier id = discipline.id();
        if (id.namespace().equals("afterlaw") || DISCIPLINES.putIfAbsent(id, discipline) != null) {
            throw new IllegalArgumentException("Reserved or already registered AFTERLAW discipline " + id);
        }
    }

    /**
     * Finds a registered discipline.
     * @param id identifier to look up
     * @return the discipline, or an empty optional if the identifier is unknown
     */
    public static synchronized Optional<Discipline> discipline(Identifier id) {
        return Optional.ofNullable(DISCIPLINES.get(id));
    }

    /**
     * Returns the registry's state at the time of the call.
     * @return an immutable snapshot ordered by namespace and path
     */
    public static synchronized List<Discipline> disciplines() {
        return List.copyOf(DISCIPLINES.values());
    }

    /**
     * Closes discipline registration for this process. Repeated calls have no effect.
     * For use by AFTERLAW's loader adapters when the first game session starts.
     */
    public static synchronized void finishRegistration() {
        registrationClosed = true;
    }
}
