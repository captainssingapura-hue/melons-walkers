package melons.innocent.walkers.seed;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The seed as it is stored: the standard body's points, its bones, and a slider read from its packed file. */
class SeedTest {

    @Test
    void theBodyItsBonesAndASliderAreThereAndWhatIsNotIsRefused() {
        final Seed seed = new Seed();
        assertEquals(19_158, seed.rows("body/base.obj").stream().filter(row -> row[0].equals("v")).count());
        assertEquals(163, seed.rows("body/bones.txt").size());
        assertEquals(19_158, seed.rows("body/weights.txt.gz").size());
        assertTrue(seed.has("body/sliders/macrodetails/universal-female-young-averagemuscle-averageweight.target.gz"));
        assertEquals(4, seed.rows("body/sliders/macrodetails/universal-female-young-maxmuscle-averageweight"
                + ".target.gz").getFirst().length, "a point's number and how far it moves, three ways");
        assertEquals(2_048, seed.picture("skins/young_asian_female.jpg").width());
        assertFalse(seed.has("body/nothing"));
        assertThrows(IllegalArgumentException.class, () -> seed.rows("body/nothing"));
    }
}
