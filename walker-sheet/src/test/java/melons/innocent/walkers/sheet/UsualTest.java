package melons.innocent.walkers.sheet;

import melons.innocent.core.posture.Biped;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The usual woman's and man's sheets. Nothing is wrong with either; the engine is told each as tall as they stand,
 * with their own hips, feet and eyes, and a stride in keeping with their height; and a sheet no body could have says
 * what is wrong with it.
 */
class UsualTest {

    @Test
    void nothingIsWrongWithEitherAndTheEngineIsToldEachAsTheyAre() {
        for (final HumanSheet sheet : List.of(new Usual().woman(), new Usual().man())) {
            assertEquals(List.of(), sheet.problems(), sheet.name());
            final Biped told = sheet.biped();
            assertEquals(sheet.tall(), told.tall());
            assertEquals(sheet.heights().hips(), told.hips());
            assertEquals(sheet.heights().eyes(), told.eyes());
            assertEquals(sheet.lengths().foot(), told.foot());
            assertEquals(new Biped().stride() * sheet.tall() / new Biped().tall(), told.stride(), 1e-9);
            assertTrue(sheet.wrists() - sheet.lengths().hand() > sheet.heights().knees(), "hands over the knees");
        }
        assertTrue(new Usual().man().tall() > new Usual().woman().tall());
    }

    @Test
    void aSheetNoBodyCouldHaveSaysWhatIsWrongWithIt() {
        final HumanSheet man = new Usual().man();
        final HumanSheet wrong = new HumanSheet("nobody", man.tall(),
                new HumanSheet.Heights(164.5, 150, 144, 40, 49.5, 8), man.lengths(), man.widths(), man.head(),
                man.thick(), man.kind());
        assertFalse(wrong.problems().isEmpty(), "its hips under its knees");
    }
}
