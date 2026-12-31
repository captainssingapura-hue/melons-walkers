package melons.innocent.walkers.body;

import melons.innocent.walkers.seed.Seed;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * Faces by number: which of the seed's sliders for the face a person has, and how much of each. The same number is
 * the same face; another number, another. A face is even from side to side: what one eye or ear has, the other has.
 *
 * <p>It makes nobody's likeness: a face is a handful of sliders taken by chance.
 *
 * @param seed where the sliders are listed
 */
public record Faces(Seed seed) {

    /** The file that lists the sliders for a face, a line each. */
    private static final String LISTED = "body/sliders/face.txt";
    /** How many sliders make a face, and the least and the most of one. */
    private static final int MANY = 12;
    private static final double LEAST = 0.25;
    private static final double MOST = 0.6;
    private static final String LEFT = "/l-";
    private static final String RIGHT = "/r-";

    /** The face numbered {@code number}: each slider's name and how much of it. */
    public Map<String, Double> of(final long number) {
        final List<String> all = new ArrayList<>();
        for (final String[] row : seed.rows(LISTED)) {
            // a side's own slider comes with its other side; ageing and moving the whole head are the recipe's
            if (!row[0].contains(RIGHT) && !row[0].contains("head-age") && !row[0].contains("head-trans")) {
                all.add(row[0]);
            }
        }
        final Random chance = new Random(number);
        final Map<String, Double> face = new TreeMap<>();
        for (int one = 0; one < MANY; one++) {
            final String name = all.get(chance.nextInt(all.size()));
            final double amount = LEAST + (MOST - LEAST) * chance.nextDouble();
            face.put(name, amount);
            if (name.contains(LEFT)) {
                face.put(name.replace(LEFT, RIGHT), amount);
            }
        }
        return face;
    }
}
