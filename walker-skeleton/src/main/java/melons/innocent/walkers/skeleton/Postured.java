package melons.innocent.walkers.skeleton;

import com.example.fxsuite.life.body.Dof;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.Walker;

/**
 * How a person holds their skeleton in each thing the engine has them do: walking by one of the walks, in the air,
 * on jets, seated and lying. Each stands on the ground by whatever of it is lowest, at nothing.
 */
public final class Postured {

    /** How far a head turns, degrees; the rest of a look is the trunk's. */
    private static final double HEAD = 70;
    private static final double SLOWEST = 50;

    private final Skeletal skeletal;
    private final Walk walk;
    private final Walker walker;

    /** Whoever {@code skeletal} is of, walking by {@code walk}. */
    public Postured(final Skeletal skeletal, final Walk walk) {
        this.skeletal = skeletal;
        this.walk = walk;
        this.walker = new Walker(skeletal.proportions());
    }

    /** The walk walked by. */
    public Walk walk() {
        return walk;
    }

    /** How much further through a stride {@code distance} centimetres more takes them, going at {@code speed}. */
    public double turns(final double distance, final double speed) {
        if (walk.marches()) {
            return distance * walk.move().cadence() / Math.max(SLOWEST, speed);
        }
        final double going = Math.max(SLOWEST, speed);
        return distance * walker.cadence(going) / going;
    }

    /** Walking, so far {@code through} a stride at {@code speed}. */
    public Rig walking(final double through, final double speed) {
        return new Rig(skeletal.proportions(), walk.pose(through, speed));
    }

    /** In the air: falling or leaping with nothing lifting them, or on jets, leaning the faster they go. */
    public Rig aloft(final boolean jets, final double speed) {
        final double[] leg = jets ? new double[] {-6, 2, 0, 14, 22, 0, 0} : new double[] {14, 3, 0, 30, 10, 0, 0};
        final double[] arm = jets ? new double[] {-18, 14, 0, 18, 85} : new double[] {12, 28, 0, 35, 85};
        return new Rig(skeletal.proportions(), Pose.of(jets ? Math.min(35, speed / 40) : 4,
                new double[] {jets ? 6 : 0, 0, 0}, leg, leg, arm, arm));
    }

    /** Seated or lying, looking {@code look} degrees round from the way they sit or lie. */
    public Rig resting(final boolean lying, final double look) {
        final double head = Math.max(-HEAD, Math.min(HEAD, look));
        final double[] leg = lying ? new double[] {0, 0, 0, 0, 0, 0, 0} : new double[] {90, 0, 0, 90, 0, 0, 0};
        final double[] arm = lying ? new double[] {0, 6, 0, 4, 0} : new double[] {22, 4, 0, 66, 0};
        Pose pose = Pose.of(0, new double[] {0, 0, look - head}, leg, leg, arm, arm);
        for (final Part part : new Part[] {Part.NECK, Part.HEAD}) {
            pose = pose.with(part, Dof.NECK_TURN, head / 2);
        }
        return new Rig(skeletal.proportions(), pose, false);
    }
}
