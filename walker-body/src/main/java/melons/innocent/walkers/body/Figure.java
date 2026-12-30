package melons.innocent.walkers.body;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.Map;

/**
 * One person's body as made: every point of it, which way the skin faces at each, and where each bone begins and
 * ends. In centimetres, in the frame every figure of the engine's stands in: across to the person's right, up,
 * ahead; the floor under the feet at nothing, the hips' joints over the frame's middle. It stands as a person at
 * rest does, its arms hanging a little out from its sides: the standard body holds them well out, and they are let
 * down here, once, each point by as much as an arm's bones move it.
 */
public final class Figure {

    private static final double CM = 10;
    /** How far out from straight down an arm hangs at rest, degrees: as the skeleton people are moved by has it. */
    private static final double OUT = 8;
    /** How much of an arm's letting down the shoulder's own bone takes, and the collar bone's. */
    private static final double SHOULDER = 0.5;
    private static final double COLLAR = 0.2;

    private final Standard standard;
    private final Vec3[] points;
    private final Vec3[] facings;
    private final double tall;
    private final Map<Boolean, Mat4> hangs;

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
        final Mat4 left = hung("upperarm01.L", "wrist.L", 1);
        final Mat4 right = hung("upperarm01.R", "wrist.R", 1);
        // the skin alone: the points that only show where bones lie are left, and a bone's place is let down as asked.
        // A point is turned as far as the arm's bones move it, a part of the way where they move it in part, and the
        // shoulder's own bones a share: so the shoulder is let down with the arm, and does not crease
        final Vec3[] hanging = new Vec3[standard.skin()];
        for (int point = 0; point < standard.skin(); point++) {
            final double leftward = arm(point, true);
            final double rightward = arm(point, false);
            // by whichever arm moves it more: a point of one hand may have a trace of the other arm's bones
            hanging[point] = leftward > rightward ? moved(hung("upperarm01.L", "wrist.L", Math.min(1, leftward)),
                    points[point]) : rightward > 0 ? moved(hung("upperarm01.R", "wrist.R", Math.min(1, rightward)),
                    points[point]) : points[point];
        }
        System.arraycopy(hanging, 0, points, 0, hanging.length);
        this.hangs = Map.of(true, left, false, right);
        this.facings = faced();
    }

    private double middle(final double[] body, final int[] which, final int way) {
        double sum = 0;
        for (final int point : which) {
            sum += body[3 * point + way];
        }
        return sum / which.length;
    }

    /** How much the bones of an arm, the left or the right, move the point numbered {@code point}: of one. */
    private double arm(final int point, final boolean left) {
        final Bound bound = new Bound();
        double sum = 0;
        for (int which = 0; which < standard.moving(point).length; which++) {
            final String bone = standard.bones().get(standard.moving(point)[which]);
            final double share = bound.ofAnArm(bound.by(bone)) ? 1 : bone.startsWith("shoulder01") ? SHOULDER
                    : bone.startsWith("clavicle") ? COLLAR : 0;
            sum += bone.endsWith(".L") == left ? share * standard.shares(point)[which] : 0;
        }
        return sum;
    }

    /** What turns an arm, held out as the standard body holds it, about its shoulder to hang as a person's does. */
    private Mat4 hung(final String shoulder, final String wrist, final double share) {
        final Vec3 from = middle(standard.head(standard.bone(shoulder)));
        final Vec3 along = middle(standard.head(standard.bone(wrist))).minus(from).unit();
        final double out = Math.sin(Math.toRadians(OUT));
        final Vec3 down = new Vec3(Math.signum(from.x()) * out, -Math.sqrt(1 - out * out), 0);
        final Vec3 about = along.cross(down);
        if (about.length() < 1e-9) {
            return new Mat4();
        }
        return new Turned(about, share * Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, along.dot(down))))))
                .matrix(from);
    }

    private Vec3 moved(final Mat4 by, final Vec3 at) {
        return new Vec3(by.at(0, 0) * at.x() + by.at(0, 1) * at.y() + by.at(0, 2) * at.z() + by.at(0, 3),
                by.at(1, 0) * at.x() + by.at(1, 1) * at.y() + by.at(1, 2) * at.z() + by.at(1, 3),
                by.at(2, 0) * at.x() + by.at(2, 1) * at.y() + by.at(2, 2) * at.z() + by.at(2, 3));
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
        return hanging(bone, middle(standard.head(standard.bone(bone))));
    }

    /** Where it ends. */
    public Vec3 tail(final String bone) {
        return hanging(bone, middle(standard.tail(standard.bone(bone))));
    }

    /** {@code at}, a place on {@code bone} as the standard body holds it, as the arms hang here. */
    private Vec3 hanging(final String bone, final Vec3 at) {
        final Bound bound = new Bound();
        return bound.ofAnArm(bound.by(bone)) ? moved(hangs.get(bone.endsWith(".L")), at) : at;
    }

    private Vec3 middle(final int[] which) {
        Vec3 sum = new Vec3(0, 0, 0);
        for (final int point : which) {
            sum = sum.plus(points[point]);
        }
        return sum.times(1.0 / which.length);
    }
}
