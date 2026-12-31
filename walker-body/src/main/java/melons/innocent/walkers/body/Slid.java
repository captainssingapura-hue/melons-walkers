package melons.innocent.walkers.body;

import melons.innocent.walkers.seed.Seed;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/**
 * The standard body moved point by point as a recipe says. Every slider is a file of points and how far each moves;
 * a slider standing between its low, middle and high body takes a share of each, and sliders that go together (sex,
 * age, muscle, weight) take the products of their shares, as the files are named for.
 *
 * @param seed     where the sliders' files are
 * @param standard the body moved
 */
public record Slid(Seed seed, Standard standard) {

    /** A slider's ends lie a little beyond nothing and one, so its middle is never wholly left. */
    private static final double BEYOND = 0.51;
    private static final double HALF = 0.5;
    private static final double LEAST = 0.01;
    private static final String FILES = "body/sliders/";

    /** A named body, and how much of it. */
    private record Share(String name, double amount) {
    }

    /** Every point of the body {@code recipe} says, in the seed's own measure and frame. */
    public double[] body(final Recipe recipe) {
        final double[] body = standard.points();
        final List<Share> sex = List.of(new Share(recipe.female() ? "female" : "male", 1 - LEAST / (2 * BEYOND)));
        final List<Share> aged = times(sex, between(recipe.age(), "", "young", "old"));
        recipe.mix().forEach((who, share) -> aged.forEach(one ->
                moved(body, "macrodetails/" + who + "-" + one.name(), one.amount() * share)));
        final List<Share> built = times(times(aged, between(recipe.muscle(), "minmuscle", "averagemuscle",
                "maxmuscle")), between(recipe.weight(), "minweight", "averageweight", "maxweight"));
        built.forEach(one -> moved(body, "macrodetails/universal-" + one.name(), one.amount()));
        times(built, taller(recipe.height())).forEach(one ->
                moved(body, "macrodetails/height/" + one.name(), one.amount()));
        times(built, between(recipe.proportions(), "uncommonproportions", "", "idealproportions")).forEach(one ->
                moved(body, "macrodetails/proportions/" + one.name(), one.amount()));
        new TreeMap<>(recipe.face()).forEach((slider, amount) -> moved(body, slider, amount));
        return body;
    }

    /** Where a slider at {@code at} stands between its low, middle and high body; a body with no name adds nothing. */
    private List<Share> between(final double at, final String low, final String middle, final String high) {
        final double down = Math.max(0, (HALF - at) / BEYOND);
        final double up = Math.max(0, (at - HALF) / BEYOND);
        final List<Share> all = new ArrayList<>();
        if (down > 0) {
            all.add(new Share(low, down));
        }
        all.add(new Share(middle, 1 - down - up));
        if (up > 0) {
            all.add(new Share(high, up));
        }
        all.removeIf(one -> one.name().isEmpty());
        return all;
    }

    /** How much taller or shorter than the middle {@code height} is; nothing, about the middle. */
    private List<Share> taller(final double height) {
        if (height > BEYOND) {
            return List.of(new Share("maxheight", (height - BEYOND) / HALF));
        }
        return height < 1 - BEYOND ? List.of(new Share("minheight", (1 - BEYOND - height) / HALF)) : List.of();
    }

    private List<Share> times(final List<Share> first, final List<Share> second) {
        final List<Share> all = new ArrayList<>();
        for (final Share one : first) {
            for (final Share other : second) {
                all.add(new Share(one.name() + "-" + other.name(), one.amount() * other.amount()));
            }
        }
        return all;
    }

    private void moved(final double[] body, final String slider, final double amount) {
        if (Math.abs(amount) <= LEAST) {
            return;
        }
        for (final String[] row : seed.rows(FILES + slider + ".target.gz")) {
            final int point = Integer.parseInt(row[0]);
            for (int way = 0; way < 3; way++) {
                body[3 * point + way] += Double.parseDouble(row[1 + way]) * amount;
            }
        }
    }
}
