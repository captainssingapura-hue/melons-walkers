package melons.innocent.walkers.proxy;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * The plain colours a proxy is drawn in, each so much red, green and blue: a person's own, so that it is told for
 * them from far off.
 *
 * @param skin   their skin
 * @param hair   their hair
 * @param top    what they wear over the trunk and upper arms
 * @param bottom what they wear from the hips down
 * @param shoes  their shoes
 */
public record Dress(Vec3 skin, Vec3 hair, Vec3 top, Vec3 bottom, Vec3 shoes) {

    private static final double DARK = 0.06;

    /** A plain set: a white top, dark blue below, dark shoes. */
    public Dress(final Vec3 skin, final Vec3 hair) {
        this(skin, hair, new Vec3(0.86, 0.86, 0.84), new Vec3(0.13, 0.17, 0.3), new Vec3(0.1, 0.09, 0.08));
    }

    /** The colour of {@code sort}. */
    public Vec3 of(final Sort sort) {
        return switch (sort) {
            case SKIN -> skin;
            case HAIR -> hair;
            case EYES -> new Vec3(DARK, DARK, DARK);
            case TOP -> top;
            case BOTTOM -> bottom;
            case SHOES -> shoes;
        };
    }
}
