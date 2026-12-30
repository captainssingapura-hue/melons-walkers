package melons.innocent.walkers.body;

import melons.innocent.walkers.seed.Seed;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FacesTest {

    @Test
    void aNumberIsAlwaysTheSameFaceAndAnotherNumberAnotherAndAFaceIsEvenFromSideToSide() {
        final Faces faces = new Faces(new Seed());
        final Map<String, Double> one = faces.of(11);
        assertEquals(one, faces.of(11));
        assertNotEquals(one, faces.of(12));
        one.forEach((slider, amount) -> {
            assertTrue(amount > 0 && amount < 1, slider + " is " + amount);
            if (slider.contains("/l-")) {
                assertEquals(amount, one.get(slider.replace("/l-", "/r-")), slider + " has its other side");
            }
        });
    }

    @Test
    void aFaceMovesTheHeadAndLeavesTheFeetWhereTheyWere() {
        final Recipe plain = new Recipe(false);
        final Figure before = new Made().figure(plain);
        final Figure after = new Made().figure(plain.faced(new Faces(new Seed()).of(11)));
        double head = 0;
        double feet = 0;
        for (final int[] face : before.standard().faces()) {
            for (final int point : face) {
                final double moved = after.at(point).minus(before.at(point)).length();
                if (before.at(point).y() > 0.9 * before.tall()) {
                    head = Math.max(head, moved);
                } else if (before.at(point).y() < 0.2 * before.tall()) {
                    feet = Math.max(feet, moved);
                }
            }
        }
        assertTrue(head > 0.1, "the head's points move: " + head + " cm");
        assertTrue(feet < 0.05, "the feet's points do not: " + feet + " cm");
    }
}
