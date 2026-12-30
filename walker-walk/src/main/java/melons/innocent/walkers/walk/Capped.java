package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.form.Follows;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.body.Skinned;
import melons.innocent.walkers.seed.Seed;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What of a head of hair casts its shadow: the hair is cards cut out by a picture, and a card is solid all over to a
 * ray, so the hair itself stands for none. This is the part of it that its picture fills, drawn in a little toward
 * its middle so the hair's own outside is not in its shade; it is drawn in no picture, and only stands.
 *
 * @param hair    the hair, fitted
 * @param picture the picture that cuts it out
 */
record Capped(Skinned.Part hair, Seed.Pixels picture) {

    /** How solid a picture is where hair counts as there, of 255; and how far in toward its middle the cap is drawn. */
    private static final int THERE = 150;
    private static final double DRAWN_IN = 0.96;

    /** The cap, following the body as the hair does. */
    Skinned.Part part() {
        final Mesh mesh = hair.mesh();
        Vec3 sum = new Vec3(0, 0, 0);
        for (final Vec3 point : mesh.points()) {
            sum = sum.plus(point);
        }
        final Vec3 middle = sum.times(1.0 / mesh.points().size());
        final Forming forming = new Forming(middle);
        final Map<Integer, Integer> known = new HashMap<>();
        final List<Follows> follows = new ArrayList<>();
        for (int triangle = 0; triangle < mesh.triangles(); triangle++) {
            final int[] corners = new int[3];
            boolean there = true;
            for (int which = 0; which < 3; which++) {
                corners[which] = mesh.corners().get(3 * triangle + which);
                there &= solid(mesh.ons().get(corners[which]));
            }
            if (there) {
                forming.faced(placed(forming, known, follows, middle, corners[0]),
                        placed(forming, known, follows, middle, corners[1]),
                        placed(forming, known, follows, middle, corners[2]));
            }
        }
        return new Skinned.Part(hair.sort(), forming.formed(), follows);
    }

    private int placed(final Forming forming, final Map<Integer, Integer> known, final List<Follows> follows,
                       final Vec3 middle, final int point) {
        return known.computeIfAbsent(point, any -> {
            follows.add(hair.follows().get(point));
            final Mesh mesh = hair.mesh();
            return forming.point(middle.plus(mesh.points().get(point).minus(middle).times(DRAWN_IN)),
                    mesh.facings().get(point), mesh.ons().get(point));
        });
    }

    /** Whether the picture is filled at {@code on}, across and then up. */
    private boolean solid(final Vec3 on) {
        final int column = Math.clamp((int) (on.x() * picture.width()), 0, picture.width() - 1);
        final int row = Math.clamp((int) ((1 - on.y()) * picture.height()), 0, picture.height() - 1);
        return (picture.points()[row * picture.width() + column] >>> 24) >= THERE;
    }
}
