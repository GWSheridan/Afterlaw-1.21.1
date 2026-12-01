package io.github.gwsheridan.afterlaw.api;

import java.util.List;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

/**
 * The loader-independent entry point to the AFTERLAW Developer API.
 * Registry operations are thread-safe during mod initialization. Entries become
 * permanent for the process once a server first starts.
 */
public final class AfterlawApi {
    /** Semantic version of the Developer API. */
    public static final String VERSION = "0.13.0";
    /** Identifier for the built-in Gravity discipline. */
    public static final Identifier GRAVITY = Identifier.parse("afterlaw:gravity");
    /** Identifier for the built-in Time discipline. */
    public static final Identifier TIME = Identifier.parse("afterlaw:time");
    /** Identifier for the built-in Thermodynamics discipline. */
    public static final Identifier THERMODYNAMICS = Identifier.parse("afterlaw:thermodynamics");
    /** Identifier for the built-in Matter discipline. */
    public static final Identifier MATTER = Identifier.parse("afterlaw:matter");
    /** Identifier for the built-in Energy discipline. */
    public static final Identifier ENERGY = Identifier.parse("afterlaw:energy");
    /** Identifier for the built-in Life discipline. */
    public static final Identifier LIFE = Identifier.parse("afterlaw:life");
    /** Identifier for the built-in Space discipline. */
    public static final Identifier SPACE = Identifier.parse("afterlaw:space");
    /** Identifier for the built-in Probability discipline. */
    public static final Identifier PROBABILITY = Identifier.parse("afterlaw:probability");
    /** Identifier for the built-in Resonance discipline. */
    public static final Identifier RESONANCE = Identifier.parse("afterlaw:resonance");
    /** Identifier for the built-in Light discipline. */
    public static final Identifier LIGHT = Identifier.parse("afterlaw:light");
    /** Identifier for the built-in Entropy discipline. */
    public static final Identifier ENTROPY = Identifier.parse("afterlaw:entropy");
    /** Identifier for the built-in Causality discipline. */
    public static final Identifier CAUSALITY = Identifier.parse("afterlaw:causality");
    /** Maximum number of probe rules evaluated per release, including built-in rules. */
    public static final int MAX_PROBE_LAWS = 32;

    private static final NavigableMap<Identifier, Discipline> DISCIPLINES = new TreeMap<>();
    private static final NavigableMap<Identifier, ProbeLaw> PROBE_LAWS = new TreeMap<>();
    private static boolean registrationClosed;

    static {
        DISCIPLINES.put(GRAVITY, new Discipline(GRAVITY, "discipline.afterlaw.gravity", 0x9565ec));
        DISCIPLINES.put(TIME, new Discipline(TIME, "discipline.afterlaw.time", 0x61cee8));
        DISCIPLINES.put(THERMODYNAMICS, new Discipline(THERMODYNAMICS, "discipline.afterlaw.thermodynamics", 0xf07832));
        DISCIPLINES.put(MATTER, new Discipline(MATTER, "discipline.afterlaw.matter", 0xbfc5cb));
        DISCIPLINES.put(ENERGY, new Discipline(ENERGY, "discipline.afterlaw.energy", 0xffcb38));
        DISCIPLINES.put(LIFE, new Discipline(LIFE, "discipline.afterlaw.life", 0x35c27c));
        DISCIPLINES.put(SPACE, new Discipline(SPACE, "discipline.afterlaw.space", 0x597dff));
        DISCIPLINES.put(PROBABILITY, new Discipline(PROBABILITY, "discipline.afterlaw.probability", 0xd958d2));
        DISCIPLINES.put(RESONANCE, new Discipline(RESONANCE, "discipline.afterlaw.resonance", 0x38cdc5));
        DISCIPLINES.put(LIGHT, new Discipline(LIGHT, "discipline.afterlaw.light", 0xffedc5));
        DISCIPLINES.put(ENTROPY, new Discipline(ENTROPY, "discipline.afterlaw.entropy", 0x991d41));
        DISCIPLINES.put(CAUSALITY, new Discipline(CAUSALITY, "discipline.afterlaw.causality", 0xc98648));
        var amethyst = new ProbeLaw(Identifier.parse("afterlaw:amethyst_field"), GRAVITY,
            Set.of(ProbeCondition.COUPLED, ProbeCondition.POWERED), Set.of(ProbeCondition.GROUNDED), -20);
        PROBE_LAWS.put(amethyst.id(), amethyst);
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
     * Registers a probe rule during common initialization, after registering its discipline.
     * @param law immutable rule using the contributing mod's namespace
     * @throws IllegalArgumentException if the discipline is unknown or the rule ID is reserved or repeated
     * @throws IllegalStateException if registration has closed or the rule limit has been reached
     */
    public static synchronized void registerProbeLaw(ProbeLaw law) {
        Objects.requireNonNull(law, "law");
        if (registrationClosed) {
            throw new IllegalStateException("AFTERLAW probe law registration has closed");
        }
        if (law.id().namespace().equals("afterlaw") || PROBE_LAWS.containsKey(law.id())) {
            throw new IllegalArgumentException("Reserved or already registered AFTERLAW probe law " + law.id());
        }
        if (!DISCIPLINES.containsKey(law.discipline())) {
            throw new IllegalArgumentException("Unknown discipline for AFTERLAW probe law " + law.id());
        }
        if (PROBE_LAWS.size() >= MAX_PROBE_LAWS) {
            throw new IllegalStateException("AFTERLAW probe law limit reached");
        }
        PROBE_LAWS.put(law.id(), law);
    }

    /**
     * Returns the probe rules registered at the time of the call.
     * @return an immutable snapshot ordered by namespace and path
     */
    public static synchronized List<ProbeLaw> probeLaws() {
        return List.copyOf(PROBE_LAWS.values());
    }

    /**
     * Closes discipline and probe law registration for this process. Repeated calls have no effect.
     * For use by AFTERLAW's loader adapters when the first game session starts.
     */
    public static synchronized void finishRegistration() {
        registrationClosed = true;
    }
}
