package melons.innocent.walkers.body;

import melons.innocent.walkers.seed.Seed;

/**
 * People made from the seed: the standard body read once, and anybody a recipe says, made from it.
 */
public final class Made {

    private final Seed seed = new Seed();
    private final Standard standard = new Standard(seed);

    /** The body {@code recipe} says. */
    public Figure figure(final Recipe recipe) {
        return new Figure(standard, new Slid(seed, standard).body(recipe));
    }
}
