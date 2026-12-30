package melons.innocent.walkers.skeleton;

import com.example.fxsuite.life.body.Dof;
import com.example.fxsuite.life.body.Gait;
import com.example.fxsuite.life.body.March;
import com.example.fxsuite.life.body.Move;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;

/**
 * The walks a person may walk by, each a way of holding the skeleton through a stride. The first is the skeleton's
 * own walk and run, as fast as the person goes; the next two are that walk held otherwise; the last two are a
 * drill's marches. A person's speed over the ground is the engine's; these say only how they hold themselves.
 */
public enum Walk {

    /** Walking and running as people do, by how fast they go. */
    NATURAL("natural", 760),
    /** A model's walk: the hips swung, each foot set before the other on one line, the arms quiet. */
    CATWALK("catwalk", 150),
    /** A brisk walk for exercise: the elbows bent and the arms driven, the trunk a little forward. */
    POWER("power walk", 230),
    /** A drill's quick march. */
    QUICK_MARCH("quick march", 0),
    /** A drill's parade step, each leg kicked out straight. */
    PARADE_STEP("parade step", 0);

    private final String said;
    private final double fastest;

    Walk(final String said, final double fastest) {
        this.said = said;
        this.fastest = fastest;
    }

    /** What it is called. */
    public String said() {
        return said;
    }

    /** Whether it is a march, in step at its own pace whatever the speed. */
    public boolean marches() {
        return fastest == 0;
    }

    /** Which of the skeleton's moves it is held by. */
    public Move move() {
        return this == QUICK_MARCH ? Move.QUICK_MARCH : this == PARADE_STEP ? Move.PARADE_STEP : Move.WALK;
    }

    /** How the skeleton is held, so far {@code through} a stride, going at {@code speed} centimetres a second. */
    public Pose pose(final double through, final double speed) {
        if (marches()) {
            return March.INSTANCE.at(move(), through, 0, false);
        }
        final Pose gait = Gait.at(through, Math.min(speed, fastest), 0, false);
        if (this == CATWALK) {
            Pose held = scaled(scaled(gait, Part.PELVIS, Dof.PELVIS_LIST, 2.6), Part.PELVIS, Dof.PELVIS_TURN, 2.2);
            for (final Part thigh : new Part[] {Part.LEFT_THIGH, Part.RIGHT_THIGH}) {
                held = held.with(thigh, Dof.HIP_SIDEWAYS, held.get(thigh, Dof.HIP_SIDEWAYS) - 5);
            }
            for (final Part arm : new Part[] {Part.LEFT_UPPER_ARM, Part.RIGHT_UPPER_ARM}) {
                held = scaled(held, arm, Dof.RAISE_FORWARD, 0.55);
            }
            return held;
        }
        if (this == POWER) {
            Pose held = gait.with(Part.CHEST, Dof.SPINE_BEND, gait.get(Part.CHEST, Dof.SPINE_BEND) + 4);
            for (final Part arm : new Part[] {Part.LEFT_UPPER_ARM, Part.RIGHT_UPPER_ARM}) {
                held = scaled(held, arm, Dof.RAISE_FORWARD, 1.7);
            }
            for (final Part fore : new Part[] {Part.LEFT_FOREARM, Part.RIGHT_FOREARM}) {
                held = held.with(fore, Dof.ELBOW, 85);
            }
            return held;
        }
        return gait;
    }

    /** {@code pose} with one way one part turns made {@code times} as much, within how far it may turn. */
    private Pose scaled(final Pose pose, final Part part, final Dof way, final double times) {
        return pose.with(part, way, pose.get(part, way) * times);
    }
}
