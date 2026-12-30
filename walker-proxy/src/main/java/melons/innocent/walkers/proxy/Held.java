package melons.innocent.walkers.proxy;

/**
 * How a person holds themselves, as the angles of their joints in degrees: what a gait or a rest gives, and what a
 * figure is posed by. Standing upright with the arms hanging, every one is nothing.
 *
 * @param tilt  how far the whole body is pitched forward about its hips
 * @param lean  how far the trunk leans forward from the waist
 * @param look  how far round the head is turned, to its right
 * @param left  the left leg and arm
 * @param right the right leg and arm
 */
public record Held(double tilt, double lean, double look, Limbs left, Limbs right) {

    /** Standing upright, the arms hanging. */
    public Held() {
        this(0, 0, 0, new Limbs(0, 0, 0, 0), new Limbs(0, 0, 0, 0));
    }

    /** The same, its head turned so far round. */
    public Held looking(final double round) {
        return new Held(tilt, lean, round, left, right);
    }
}
