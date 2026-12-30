package melons.innocent.walkers.body;

import java.util.BitSet;

/**
 * The least of a body that is always covered, worked out once on the standard body and said by its faces: so it is
 * the same faces on everybody made from it, whatever their recipe, and nobody is ever drawn without it. Briefs for
 * everyone: from the fork up to a little over the hips' joints, cut away from the fork to each side so the legs are
 * free, front and back alike. For a woman a band besides, round the chest, as high as her breasts are.
 *
 * @param standard the standard body
 */
public record Covering(Standard standard) {

    /** How far over the hips' joints the briefs come, in the seed's measure, decimetres. */
    private static final double OVER = 0.55;
    /** How high the briefs are at each side. */
    private static final double SIDE = 0.5;
    /** How far under the fork they are taken to begin, so the fork itself is within them. */
    private static final double UNDER = 0.12;
    /** How much a breast's bone moves a point for the point to be of a breast. */
    private static final double OF_A_BREAST = 0.25;
    private static final double MARGIN = 0.12;

    /** The skin's faces that the briefs are, by their numbers. */
    public BitSet briefs() {
        final double top = standard.at(standard.head(standard.bone("upperleg01.L"))[0], 1) + OVER;
        double fork = Double.MAX_VALUE;
        double wide = 0;
        for (int point = 0; point < standard.skin(); point++) {
            if (trunk(point) && Math.abs(standard.at(point, 0)) < 0.05) {
                fork = Math.min(fork, standard.at(point, 1));
            }
            if (trunk(point) && Math.abs(standard.at(point, 1) - top) < 0.2) {
                wide = Math.max(wide, Math.abs(standard.at(point, 0)));
            }
        }
        final BitSet faces = new BitSet();
        for (int face = 0; face < standard.faces().size(); face++) {
            final double[] middle = middle(face);
            final double least = fork - UNDER + Math.min(1, Math.abs(middle[0]) / wide) * (top - SIDE - fork + UNDER);
            faces.set(face, lower(face) && middle[1] <= top && middle[1] >= least);
        }
        return faces;
    }

    /** The faces that a woman's band is. */
    public BitSet band() {
        double low = Double.MAX_VALUE;
        double high = -Double.MAX_VALUE;
        for (int point = 0; point < standard.skin(); point++) {
            if (breast(point) >= OF_A_BREAST) {
                low = Math.min(low, standard.at(point, 1));
                high = Math.max(high, standard.at(point, 1));
            }
        }
        final BitSet faces = new BitSet();
        for (int face = 0; face < standard.faces().size(); face++) {
            final double up = middle(face)[1];
            faces.set(face, chest(face) && up >= low - MARGIN && up <= high + MARGIN);
        }
        return faces;
    }

    /** How much of the skin {@code faces} are, of one, by area on the standard body. */
    public double share(final BitSet faces) {
        double all = 0;
        double theirs = 0;
        for (int face = 0; face < standard.faces().size(); face++) {
            final double area = area(standard.faces().get(face));
            all += area;
            theirs += faces.get(face) ? area : 0;
        }
        return theirs / all;
    }

    /** How much the breasts' bones move the point numbered {@code point}. */
    double breast(final int point) {
        double sum = 0;
        for (int which = 0; which < standard.moving(point).length; which++) {
            sum += standard.bones().get(standard.moving(point)[which]).startsWith("breast")
                    ? standard.shares(point)[which] : 0;
        }
        return sum;
    }

    private String lead(final int point) {
        int most = 0;
        for (int which = 1; which < standard.moving(point).length; which++) {
            most = standard.shares(point)[which] > standard.shares(point)[most] ? which : most;
        }
        return standard.bones().get(standard.moving(point)[most]);
    }

    private boolean trunk(final int point) {
        final String lead = lead(point);
        return lead.equals("root") || lead.startsWith("pelvis") || lead.startsWith("spine");
    }

    /** Whether a face is of the trunk's foot or the tops of the legs: where briefs may lie. */
    private boolean lower(final int face) {
        for (final int point : standard.faces().get(face)) {
            if (!trunk(point) && !lead(point).startsWith("upperleg")) {
                return false;
            }
        }
        return true;
    }

    /** Whether a face is of the chest and no arm: where a band may lie. */
    private boolean chest(final int face) {
        for (final int point : standard.faces().get(face)) {
            final String lead = lead(point);
            if (!lead.startsWith("spine") && !lead.startsWith("breast") && !lead.startsWith("clavicle")
                    && !lead.startsWith("shoulder")) {
                return false;
            }
        }
        return true;
    }

    private double[] middle(final int face) {
        final int[] points = standard.faces().get(face);
        final double[] sum = new double[3];
        for (final int point : points) {
            for (int way = 0; way < 3; way++) {
                sum[way] += standard.at(point, way) / points.length;
            }
        }
        return sum;
    }

    private double area(final int[] face) {
        double area = 0;
        for (int corner = 1; corner + 1 < face.length; corner++) {
            final double[] one = new double[3];
            final double[] other = new double[3];
            for (int way = 0; way < 3; way++) {
                one[way] = standard.at(face[corner], way) - standard.at(face[0], way);
                other[way] = standard.at(face[corner + 1], way) - standard.at(face[0], way);
            }
            final double across = one[1] * other[2] - one[2] * other[1];
            final double up = one[2] * other[0] - one[0] * other[2];
            final double along = one[0] * other[1] - one[1] * other[0];
            area += Math.sqrt(across * across + up * up + along * along) / 2;
        }
        return area;
    }
}
