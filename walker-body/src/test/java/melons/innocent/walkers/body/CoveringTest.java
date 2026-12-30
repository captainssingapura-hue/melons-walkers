package melons.innocent.walkers.body;

import melons.innocent.walkers.seed.Seed;
import org.junit.jupiter.api.Test;

import java.util.BitSet;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The least that is always covered, on the standard body: the briefs hold the fork and everything of the trunk's
 * foot before and behind it, are alike left and right, and are a small share of the skin; a woman's band holds every
 * point of her breasts.
 */
class CoveringTest {

    private final Standard standard = new Standard(new Seed());
    private final Covering covering = new Covering(standard);

    @Test
    void theBriefsHoldTheForkAndTheBandTheBreastsAndBothAreSmall() {
        final BitSet briefs = covering.briefs();
        final BitSet band = covering.band();
        System.out.println("briefs " + covering.share(briefs) + " of the skin in " + briefs.cardinality()
                + " faces, a band " + covering.share(band) + " in " + band.cardinality());
        assertTrue(covering.share(briefs) > 0.03 && covering.share(briefs) < 0.09);
        assertTrue(covering.share(band) > 0.02 && covering.share(band) < 0.09);
        final double joints = standard.at(standard.head(standard.bone("upperleg01.L"))[0], 1);
        double left = 0;
        double right = 0;
        for (int face = 0; face < standard.faces().size(); face++) {
            double across = 0;
            double up = 0;
            double breast = 0;
            for (final int point : standard.faces().get(face)) {
                across += standard.at(point, 0) / standard.faces().get(face).length;
                up += standard.at(point, 1) / standard.faces().get(face).length;
                breast = Math.max(breast, covering.breast(point));
            }
            if (Math.abs(across) < 0.45 && up < joints + 0.3 && up > joints - 1.2 && briefs.get(face)) {
                left += across < 0 ? 1 : 0;
                right += across > 0 ? 1 : 0;
            }
            if (Math.abs(across) < 0.3 && up < joints + 0.3 && up > joints - 0.8) {
                assertTrue(briefs.get(face) || legs(face), "the middle of the trunk's foot is covered: face " + face);
            }
            assertTrue(breast < 0.5 || band.get(face), "a breast is within the band: face " + face);
        }
        assertTrue(left > 20 && Math.abs(left - right) <= 2, "alike left and right: " + left + ", " + right);
    }

    /** Whether a face is wholly of the legs below their tops, which no briefs need hold. */
    private boolean legs(final int face) {
        for (final int point : standard.faces().get(face)) {
            double leg = 0;
            for (int which = 0; which < standard.moving(point).length; which++) {
                final String bone = standard.bones().get(standard.moving(point)[which]);
                leg += bone.startsWith("upperleg02") || bone.startsWith("lowerleg") ? standard.shares(point)[which] : 0;
            }
            if (leg < 0.5) {
                return false;
            }
        }
        return true;
    }
}
