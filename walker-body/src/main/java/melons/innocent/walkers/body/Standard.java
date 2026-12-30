package melons.innocent.walkers.body;

import melons.innocent.walkers.seed.Seed;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The standard body as the seed has it, read once: its points, the faces of its skin, its bones, each with the
 * points its two ends are the middle of, and for every point the four bones that move it most. In the seed's own
 * measure and frame: decimetres, across to the person's left, up, ahead. The points of the skin come first; those
 * after them are helpers that only show where bones and clothes belong.
 */
public final class Standard {

    private static final int MOST = 4;

    private final double[] base;
    private final List<int[]> faces = new ArrayList<>();
    private final List<int[]> pictured = new ArrayList<>();
    private final List<double[]> places = new ArrayList<>();
    private final List<String> bones = new ArrayList<>();
    private final Map<String, Integer> numbered = new HashMap<>();
    private final List<int[]> heads = new ArrayList<>();
    private final List<int[]> tails = new ArrayList<>();
    private final int[][] moving;
    private final double[][] shares;
    private final int skin;

    /** The standard body of {@code seed}. */
    public Standard(final Seed seed) {
        final List<double[]> points = new ArrayList<>();
        String group = "";
        int highest = 0;
        for (final String[] row : seed.rows("body/base.obj")) {
            if (row[0].equals("v")) {
                points.add(new double[] {Double.parseDouble(row[1]), Double.parseDouble(row[2]),
                    Double.parseDouble(row[3])});
            } else if (row[0].equals("vt")) {
                places.add(new double[] {Double.parseDouble(row[1]), Double.parseDouble(row[2])});
            } else if (row[0].equals("g")) {
                group = row[1];
            } else if (row[0].equals("f") && group.equals("body")) {
                final int[] face = face(row, false);
                faces.add(face);
                pictured.add(face(row, true));
                for (final int point : face) {
                    highest = Math.max(highest, point);
                }
            }
        }
        this.skin = highest + 1;
        this.base = new double[points.size() * 3];
        for (int point = 0; point < points.size(); point++) {
            System.arraycopy(points.get(point), 0, base, 3 * point, 3);
        }
        for (final String[] row : seed.rows("body/bones.txt")) {
            numbered.put(row[0], bones.size());
            bones.add(row[0]);
            heads.add(numbers(row[2]));
            tails.add(numbers(row[3]));
        }
        this.moving = new int[points.size()][];
        this.shares = new double[points.size()][];
        for (final String[] row : seed.rows("body/weights.txt.gz")) {
            weighed(row);
        }
    }

    /** A face's points, or their places on a picture, from "f 1/1 2/2 3/3 4/4", which counts from one. */
    private int[] face(final String[] row, final boolean places) {
        final int[] face = new int[row.length - 1];
        for (int corner = 1; corner < row.length; corner++) {
            final int stroke = row[corner].indexOf('/');
            final String word = places ? row[corner].substring(stroke + 1) : row[corner].substring(0, stroke);
            face[corner - 1] = Integer.parseInt(word) - 1;
        }
        return face;
    }

    private int[] numbers(final String listed) {
        final List<Integer> all = new ArrayList<>();
        int from = 0;
        while (from <= listed.length()) {
            final int comma = listed.indexOf(',', from);
            final int to = comma < 0 ? listed.length() : comma;
            all.add(Integer.parseInt(listed.substring(from, to)));
            from = to + 1;
        }
        return all.stream().mapToInt(Integer::intValue).toArray();
    }

    /** A row of the weights: a point, then bones and how much each moves it; the four strongest kept, all of one. */
    private void weighed(final String[] row) {
        final int point = Integer.parseInt(row[0]);
        final int pairs = (row.length - 1) / 2;
        final int[] which = new int[Math.min(MOST, pairs)];
        final double[] much = new double[which.length];
        for (int pair = 0; pair < pairs; pair++) {
            final int bone = numbered.get(row[1 + 2 * pair]);
            final double share = Double.parseDouble(row[2 + 2 * pair]);
            int weakest = 0;
            for (int kept = 1; kept < which.length; kept++) {
                weakest = much[kept] < much[weakest] ? kept : weakest;
            }
            if (share > much[weakest]) {
                which[weakest] = bone;
                much[weakest] = share;
            }
        }
        double sum = 0;
        for (final double one : much) {
            sum += one;
        }
        for (int kept = 0; kept < much.length; kept++) {
            much[kept] = sum > 0 ? much[kept] / sum : 1.0 / much.length;
        }
        moving[point] = which;
        shares[point] = much;
    }

    /** Every point's three numbers, one after another: a copy, to be moved. */
    public double[] points() {
        return base.clone();
    }

    /** How many of the points are of the skin. */
    public int skin() {
        return skin;
    }

    /** The skin's faces, each its points going round. */
    public List<int[]> faces() {
        return faces;
    }

    /** For each of the skin's faces, in their order, which place on a skin's picture each of its corners has. */
    public List<int[]> pictured() {
        return pictured;
    }

    /** The place numbered {@code place} on a skin's picture: across it from its left, and up it from its foot. */
    public double[] place(final int place) {
        return places.get(place);
    }

    /** Where the point numbered {@code point} is on the standard body, one of its three numbers. */
    public double at(final int point, final int way) {
        return base[3 * point + way];
    }

    /** The bones' names, a parent always before its children. */
    public List<String> bones() {
        return bones;
    }

    /** The number of the bone called {@code name}. */
    public int bone(final String name) {
        final Integer number = numbered.get(name);
        if (number == null) {
            throw new IllegalArgumentException("the standard body has no bone called " + name);
        }
        return number;
    }

    /** The points the bone numbered {@code bone} begins in the middle of. */
    public int[] head(final int bone) {
        return heads.get(bone);
    }

    /** The points it ends in the middle of. */
    public int[] tail(final int bone) {
        return tails.get(bone);
    }

    /** The bones that move {@code point}; none, for a helper no bone moves. */
    public int[] moving(final int point) {
        return moving[point] == null ? new int[0] : moving[point];
    }

    /** How much each of those moves it, all of one together. */
    public double[] shares(final int point) {
        return shares[point] == null ? new double[0] : shares[point];
    }
}
