package melons.innocent.walkers.body;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * One person's body as made: every point of it, which way the skin faces at each, and where each bone begins and
 * ends. In centimetres, in the frame every figure of the engine's stands in: across to the person's right, up,
 * ahead; the floor under the feet at nothing, the hips' joints over the frame's middle. It stands as the standard
 * body does, its arms held out and down.
 */
public final class Figure {

    private static final double CM = 10;

    private final Standard standard;
    private final Vec3[] points;
    private final Vec3[] facings;
    private final double tall;

    /** The body whose points, in the seed's measure and frame, are {@code body}. */
    public Figure(final Standard standard, final double[] body) {
        this.standard = standard;
        this.points = new Vec3[body.length / 3];
        double low = Double.MAX_VALUE;
        double high = -Double.MAX_VALUE;
        for (int point = 0; point < standard.skin(); point++) {
            low = Math.min(low, body[3 * point + 1]);
            high = Math.max(high, body[3 * point + 1]);
        }
        final double back = (middle(body, standard.head(standard.bone("upperleg01.L")), 2)
                + middle(body, standard.head(standard.bone("upperleg01.R")), 2)) / 2;
        for (int point = 0; point < points.length; point++) {
            // the seed's across is to the left: turned over, so left is less than nothing here
            points[point] = new Vec3(-body[3 * point] * CM, (body[3 * point + 1] - low) * CM,
                    (body[3 * point + 2] - back) * CM);
        }
        this.tall = (high - low) * CM;
        this.facings = faced();
    }

    private double middle(final double[] body, final int[] which, final int way) {
        double sum = 0;
        for (final int point : which) {
            sum += body[3 * point + way];
        }
        return sum / which.length;
    }

    /** Which way the skin faces at each of its points: its faces' own facings, each by how large it is, added up. */
    private Vec3[] faced() {
        final Vec3[] sums = new Vec3[standard.skin()];
        java.util.Arrays.fill(sums, new Vec3(0, 0, 0));
        for (final int[] face : standard.faces()) {
            Vec3 across = new Vec3(0, 0, 0);
            for (int corner = 1; corner + 1 < face.length; corner++) {
                // turned over from the seed's frame, a face goes round the other way
                across = across.plus(points[face[corner + 1]].minus(points[face[0]])
                        .cross(points[face[corner]].minus(points[face[0]])));
            }
            for (final int point : face) {
                sums[point] = sums[point].plus(across);
            }
        }
        for (int point = 0; point < sums.length; point++) {
            sums[point] = sums[point].length() > 0 ? sums[point].unit() : new Vec3(0, 1, 0);
        }
        return sums;
    }

    /** The standard body it was made from. */
    public Standard standard() {
        return standard;
    }

    /** How tall it stands. */
    public double tall() {
        return tall;
    }

    /** Where the point numbered {@code point} is. */
    public Vec3 at(final int point) {
        return points[point];
    }

    /** Which way the skin faces there. */
    public Vec3 facing(final int point) {
        return facings[point];
    }

    /** Where the bone called {@code bone} begins. */
    public Vec3 head(final String bone) {
        return middle(standard.head(standard.bone(bone)));
    }

    /** Where it ends. */
    public Vec3 tail(final String bone) {
        return middle(standard.tail(standard.bone(bone)));
    }

    private Vec3 middle(final int[] which) {
        Vec3 sum = new Vec3(0, 0, 0);
        for (final int point : which) {
            sum = sum.plus(points[point]);
        }
        return sum.times(1.0 / which.length);
    }
}
