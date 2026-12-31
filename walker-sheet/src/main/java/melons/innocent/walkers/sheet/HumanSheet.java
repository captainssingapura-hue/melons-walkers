package melons.innocent.walkers.sheet;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.posture.Biped;

import java.util.ArrayList;
import java.util.List;

/**
 * A person's sheet: the figures an engine goes by, and all it goes by. Standing upright with the arms hanging, in
 * centimetres, the floor under the feet at nothing. A proxy is made from it and nothing else, and a finished person
 * is held to it.
 *
 * @param name    whose it is
 * @param tall    how tall they stand
 * @param heights how high their joints and their eyes are
 * @param lengths how long their arms' parts and their feet are
 * @param widths  how wide and deep their trunk is
 * @param head    how big their head is
 * @param thick   how thick their neck and limbs are
 * @param kind    which kind of person they are, a leaf of {@link Humans}
 */
public record HumanSheet(String name, double tall, Heights heights, Lengths lengths, Widths widths, Head head,
                         Thick thick, Node kind) {

    /** A man of 188 cm is the engine's own figure: what a stride is reckoned from. */
    private static final double ENGINES = 188;

    /**
     * How high things are over the floor.
     *
     * @param eyes      the eyes
     * @param neck      the foot of the neck, where it leaves the shoulders
     * @param shoulders the shoulders' joints
     * @param hips      the hips' joints
     * @param knees     the knees
     * @param ankles    the ankles
     */
    public record Heights(double eyes, double neck, double shoulders, double hips, double knees, double ankles) {
    }

    /**
     * How long things are.
     *
     * @param upperArm shoulder to elbow
     * @param forearm  elbow to wrist
     * @param hand     wrist to fingertips
     * @param foot     heel to toe
     */
    public record Lengths(double upperArm, double forearm, double hand, double foot) {
    }

    /**
     * How wide the trunk is, and how deep from front to back.
     *
     * @param shoulders from one shoulder's joint to the other
     * @param hips      from one hip's joint to the other
     * @param chest     the chest across
     * @param chestDeep the chest front to back
     * @param waist     the waist across
     * @param waistDeep the waist front to back
     * @param pelvis    the pelvis across
     * @param pelvisDeep the pelvis front to back
     */
    public record Widths(double shoulders, double hips, double chest, double chestDeep, double waist,
                         double waistDeep, double pelvis, double pelvisDeep) {
    }

    /**
     * The head, chin to crown.
     *
     * @param tall how tall
     * @param wide how wide
     * @param deep how deep, front to back
     */
    public record Head(double tall, double wide, double deep) {
    }

    /**
     * How thick things are, through their middles.
     *
     * @param neck     the neck
     * @param upperArm the upper arm
     * @param forearm  the forearm
     * @param thigh    the thigh
     * @param shin     the shin
     */
    public record Thick(double neck, double upperArm, double forearm, double thigh, double shin) {
    }

    /** How big they are as the engine that walks them is told it. */
    public Biped biped() {
        final Biped engines = new Biped();
        final double times = tall / ENGINES;
        return new Biped(tall, widths.shoulders() + 2 * thick.upperArm(), heights.hips(), widths.hips(),
                lengths.foot(), engines.stride() * times, engines.strides() * times, heights.eyes());
    }

    /** How high the wrists hang, the arms straight down. */
    public double wrists() {
        return heights.shoulders() - lengths.upperArm() - lengths.forearm();
    }

    /** What is wrong with it, in words: nothing, of a sheet a body could have. */
    public List<String> problems() {
        final List<String> wrong = new ArrayList<>();
        final double[] rising = {0, heights.ankles(), heights.knees(), heights.hips(), heights.shoulders(),
            heights.neck(), tall - head.tall(), heights.eyes(), tall};
        for (int which = 1; which < rising.length; which++) {
            if (!(rising[which] > rising[which - 1])) {
                wrong.add(name + ": its heights do not rise from the floor to the crown, at the " + which + "th: "
                        + rising[which - 1] + " then " + rising[which]);
            }
        }
        if (wrists() - lengths.hand() <= heights.knees()) {
            wrong.add(name + ": its hands hang to its knees or lower");
        }
        if (widths.hips() >= widths.pelvis() || widths.shoulders() < widths.waist()) {
            wrong.add(name + ": its joints lie outside its trunk");
        }
        return wrong;
    }
}
