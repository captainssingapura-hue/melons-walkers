package melons.innocent.walkers.body;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.seed.Seed;
import org.junit.jupiter.api.Test;

import java.util.BitSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The garment of leaves, with no card: on the man and on the woman as they stand, looked at squarely from outside,
 * most of what is always covered has a leaf before it, the plain covering being there for the rest; every point of
 * a leaf follows some bone; and the woman has leaves the man has not.
 */
class LeafedTest {

    private static final double REACH = 30;

    private final Made made = new Made();
    private final Covering covering = new Covering(new Standard(new Seed()));

    @Test
    void mostOfWhatIsCoveredHasALeafBeforeItAndEveryLeafFollowsABone() {
        final Mesh his = hidden(false, 0.6);
        final Mesh hers = hidden(true, 0.6);
        assertTrue(hers.triangles() > his.triangles(), "a band of leaves besides");
    }

    private Mesh hidden(final boolean female, final double least) {
        final Figure figure = made.figure(new Recipe(female));
        final Skinned.Part garment = new Leafed(figure, female).part();
        final Mesh leaves = garment.mesh();
        assertEquals(leaves.points().size(), garment.follows().size());
        final BitSet covered = covering.briefs();
        if (female) {
            covered.or(covering.band());
        }
        int behind = 0;
        for (int face = covered.nextSetBit(0); face >= 0; face = covered.nextSetBit(face + 1)) {
            Vec3 at = new Vec3(0, 0, 0);
            Vec3 faces = new Vec3(0, 0, 0);
            final int[] points = figure.standard().faces().get(face);
            for (final int point : points) {
                at = at.plus(figure.at(point).times(1.0 / points.length));
                faces = faces.plus(figure.facing(point));
            }
            behind += met(leaves, at, faces.unit()) ? 1 : 0;
        }
        final double share = (double) behind / covered.cardinality();
        System.out.println((female ? "the woman: " : "the man: ") + leaves.triangles() + " faces of leaves, before "
                + share + " of the " + covered.cardinality() + " covered faces");
        assertTrue(share > least, "a leaf before most of what is covered: " + share);
        return leaves;
    }

    /** Whether the way {@code along} from {@code from} meets any face of {@code mesh} within reach. */
    private boolean met(final Mesh mesh, final Vec3 from, final Vec3 along) {
        for (int triangle = 0; triangle < mesh.triangles(); triangle++) {
            final Vec3 first = mesh.corner(triangle, 0);
            final Vec3 one = mesh.corner(triangle, 1).minus(first);
            final Vec3 other = mesh.corner(triangle, 2).minus(first);
            final Vec3 across = along.cross(other);
            final double facing = one.dot(across);
            if (Math.abs(facing) < 1e-9) {
                continue;
            }
            final Vec3 off = from.minus(first);
            final double u = off.dot(across) / facing;
            final Vec3 turned = off.cross(one);
            final double v = along.dot(turned) / facing;
            final double far = other.dot(turned) / facing;
            if (u >= 0 && v >= 0 && u + v <= 1 && far > 0 && far < REACH) {
                return true;
            }
        }
        return false;
    }
}
