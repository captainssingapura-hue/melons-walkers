package melons.innocent.walkers.body;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.proxy.Bone;
import melons.innocent.walkers.sheet.HumanSheet;

import java.util.function.IntPredicate;

/**
 * A made body measured into its sheet: its joints where its bones begin, its lengths between them, its widths and
 * thicknesses across its skin. So the person's proxy, made from that sheet, has its joints where the person's are,
 * and whatever is worked out on the proxy holds for the person.
 *
 * @param figure the body measured
 */
public record Measured(Figure figure) {

    private static final double BAND = 2;
    private static final double OUT = 0.35;

    /** Its sheet, called {@code name}, of the {@code kind} of person it is. */
    public HumanSheet sheet(final String name, final Node kind) {
        final double shoulders = figure.head("upperarm01.L").y();
        final double hips = figure.head("upperleg01.L").y();
        final double neck = figure.head("neck01").y();
        final double eyes = figure.head("eye.L").y();
        final double span = shoulders - hips;
        final HumanSheet.Thick thick = new HumanSheet.Thick(
                round("neck01", "head", point -> by(point) == Bone.NECK),
                round("upperarm01.L", "lowerarm01.L", point -> by(point) == Bone.LEFT_UPPER_ARM),
                round("lowerarm01.L", "wrist.L", point -> by(point) == Bone.LEFT_FOREARM),
                round("upperleg01.L", "lowerleg01.L", point -> by(point) == Bone.LEFT_THIGH),
                round("lowerleg01.L", "foot.L", point -> by(point) == Bone.LEFT_SHIN));
        final IntPredicate trunk = point -> by(point) == Bone.PELVIS || by(point) == Bone.ABDOMEN
                || by(point) == Bone.CHEST;
        final double chin = neck + 0.45 * (eyes - neck);
        final IntPredicate head = point -> by(point) == Bone.HEAD && figure.at(point).y() > chin;
        return new HumanSheet(name, figure.tall(),
                new HumanSheet.Heights(eyes, neck, shoulders, hips, figure.head("lowerleg01.L").y(),
                        figure.head("foot.L").y()),
                new HumanSheet.Lengths(between("upperarm01.L", "lowerarm01.L"), between("lowerarm01.L", "wrist.L"),
                        figure.tail("finger3-3.L").minus(figure.head("wrist.L")).length(),
                        reach(point -> by(point) == Bone.LEFT_FOOT || by(point) == Bone.LEFT_TOES, 2)),
                new HumanSheet.Widths(2 * Math.abs(figure.head("upperarm01.L").x()) - 2 * OUT * thick.upperArm(),
                        Math.abs(figure.head("upperleg01.L").x() - figure.head("upperleg01.R").x()),
                        reach(at(trunk, hips + 0.72 * span), 0), reach(at(trunk, hips + 0.72 * span), 2),
                        reach(at(trunk, hips + 0.42 * span), 0), reach(at(trunk, hips + 0.42 * span), 2),
                        reach(at(trunk, hips), 0), reach(at(trunk, hips), 2)),
                new HumanSheet.Head(figure.tall() - chin, reach(head, 0), reach(head, 2)), thick, kind);
    }

    /** The proxy's bone the point numbered {@code point} goes with most. */
    Bone by(final int point) {
        return new Bound().by(lead(point));
    }

    /** The name of the standard body's bone that moves it most. */
    private String lead(final int point) {
        final int[] moving = figure.standard().moving(point);
        final double[] shares = figure.standard().shares(point);
        int most = 0;
        for (int which = 1; which < moving.length; which++) {
            most = shares[which] > shares[most] ? which : most;
        }
        return figure.standard().bones().get(moving[most]);
    }

    private double between(final String from, final String to) {
        return figure.head(to).minus(figure.head(from)).length();
    }

    private IntPredicate at(final IntPredicate which, final double high) {
        return point -> which.test(point) && Math.abs(figure.at(point).y() - high) < BAND;
    }

    /** How far the skin's points that are {@code which} reach from one side to the other, the {@code way}th way. */
    private double reach(final IntPredicate which, final int way) {
        double least = Double.MAX_VALUE;
        double most = -Double.MAX_VALUE;
        for (int point = 0; point < figure.standard().skin(); point++) {
            if (which.test(point)) {
                final Vec3 at = figure.at(point);
                final double here = way == 0 ? at.x() : way == 1 ? at.y() : at.z();
                least = Math.min(least, here);
                most = Math.max(most, here);
            }
        }
        return most - least;
    }

    /** How thick the limb is between where two bones begin: twice how far its skin's middle stretch lies from it. */
    private double round(final String from, final String to, final IntPredicate which) {
        final Vec3 begins = figure.head(from);
        final Vec3 along = figure.head(to).minus(begins);
        double sum = 0;
        int counted = 0;
        for (int point = 0; point < figure.standard().skin(); point++) {
            if (which.test(point)) {
                final Vec3 off = figure.at(point).minus(begins);
                final double far = off.dot(along) / along.dot(along);
                if (far > 0.35 && far < 0.65) {
                    sum += off.minus(along.times(far)).length();
                    counted++;
                }
            }
        }
        return counted == 0 ? 0 : 2 * sum / counted;
    }
}
