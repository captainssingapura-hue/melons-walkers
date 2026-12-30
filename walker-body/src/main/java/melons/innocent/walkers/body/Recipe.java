package melons.innocent.walkers.body;

import java.util.Map;

/**
 * How a person's body is made from the standard one: where each main slider stands, from nothing to one, a half
 * being the middle; and which of the standard bodies it is mixed from, their shares adding up to one. Everyone is an
 * adult: an age of a half is about twenty-five years, one about ninety, and less than a half is refused.
 *
 * @param female      whether a woman's body, else a man's
 * @param age         how old
 * @param muscle      how muscular
 * @param weight      how heavy
 * @param height      how tall
 * @param proportions how far toward the ideal proportions, or away
 * @param mix         the standard bodies mixed, by name: african, asian, caucasian
 */
public record Recipe(boolean female, double age, double muscle, double weight, double height, double proportions,
                     Map<String, Double> mix) {

    private static final double HALF = 0.5;
    private static final double THIRD = 1.0 / 3;

    public Recipe {
        if (age < HALF) {
            throw new IllegalArgumentException("adults only: an age is a half or more, not " + age);
        }
        mix = Map.copyOf(mix);
        final double sum = mix.values().stream().mapToDouble(Double::doubleValue).sum();
        if (Math.abs(sum - 1) > 1e-6) {
            throw new IllegalArgumentException("a mix's shares add up to one, not " + sum);
        }
    }

    /** The usual body of its sex: every slider in the middle, the three standard bodies mixed alike. */
    public Recipe(final boolean female) {
        this(female, HALF, HALF, HALF, HALF, HALF, Map.of("african", THIRD, "asian", THIRD, "caucasian", THIRD));
    }

    /** The same, so tall. */
    public Recipe tall(final double high) {
        return new Recipe(female, age, muscle, weight, high, proportions, mix);
    }
}
