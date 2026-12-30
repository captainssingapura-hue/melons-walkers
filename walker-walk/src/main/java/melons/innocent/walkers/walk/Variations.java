package melons.innocent.walkers.walk;

import melons.innocent.walkers.body.Recipe;
import melons.innocent.walkers.skeleton.Walk;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The people there are to try, each of another build and each with a walk of their own: for judging how people
 * look and move. Their recipes are set by eye.
 *
 * @param said a walk every one of them is to walk by, if one is said; else each by their own
 */
public record Variations(Optional<Walk> said) {

    /** As {@code -Dwalker.walk=} says, by a walk's name or how it begins; each by their own, unless said. */
    public Variations() {
        this(walk(System.getProperty("walker.walk", "")));
    }

    private static Optional<Walk> walk(final String word) {
        final String wanted = word.trim().toLowerCase(Locale.ROOT).replace('_', ' ');
        for (final Walk walk : Walk.values()) {
            if (!wanted.isEmpty() && walk.said().startsWith(wanted)) {
                return Optional.of(walk);
            }
        }
        return Optional.empty();
    }

    /** All of them. */
    public List<Cast> all() {
        final List<Cast> all = List.of(
                new Cast("a man, walking", new Recipe(false), "young_asian_male", Walk.NATURAL, "short02", "brown"),
                new Cast("a woman, on the catwalk", new Recipe(true), "young_caucasian_female", Walk.CATWALK,
                        "bob01", "green"),
                new Cast("a tall lean man, at the quick march", new Recipe(false, 0.5, 0.55, 0.3, 0.85, 0.6,
                        Map.of("asian", 1.0)), "young_caucasian_male2", Walk.QUICK_MARCH, "short04", "blue"),
                new Cast("a strong man, power walking", new Recipe(false, 0.55, 0.9, 0.6, 0.6, 0.6,
                        Map.of("african", 1.0)), "young_african_male", Walk.POWER, "short03", "brown"),
                new Cast("an older woman, walking", new Recipe(true, 0.85, 0.4, 0.65, 0.4, 0.5,
                        Map.of("caucasian", 1.0)), "old_caucasian_female", Walk.NATURAL, "bob02", "blue"),
                new Cast("a small slight woman, at the parade step", new Recipe(true, 0.5, 0.4, 0.25, 0.2, 0.6,
                        Map.of("asian", 1.0)), "young_asian_female", Walk.PARADE_STEP, "ponytail01", "brown"),
                new Cast("a heavy man, walking", new Recipe(false, 0.7, 0.5, 0.9, 0.5, 0.4,
                        Map.of("caucasian", 1.0)), "middleage_caucasian_male", Walk.NATURAL, "short01", "green"),
                new Cast("a tall woman, on the catwalk", new Recipe(true, 0.5, 0.5, 0.3, 0.9, 0.8,
                        Map.of("african", 1.0)), "young_african_female", Walk.CATWALK, "afro01", "brown"));
        return said.map(walk -> all.stream().map(cast -> cast.walking(walk)).toList()).orElse(all);
    }
}
