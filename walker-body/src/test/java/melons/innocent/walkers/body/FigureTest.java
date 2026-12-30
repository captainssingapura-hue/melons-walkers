package melons.innocent.walkers.body;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.proxy.Bone;
import melons.innocent.walkers.proxy.Held;
import melons.innocent.walkers.proxy.Jointed;
import melons.innocent.walkers.sheet.HumanSheet;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * People made from the seed, with no card. The usual man and woman stand on the floor, as tall as a grown person,
 * left on the left; their skin faces outward; their sheet has nothing wrong with it and has their joints where
 * their bones begin; their skin is every face of the standard body's, in three sorts, each point with its place on
 * a skin's picture; and standing, their arms hang with the wrists where the sheet says. Nobody under age is made.
 */
class FigureTest {

    private final Made made = new Made();

    @Test
    void theUsualManAndWomanStandAsGrownPeopleWithNothingWrongWithTheirSheets() {
        for (final boolean female : new boolean[] {false, true}) {
            final Figure figure = made.figure(new Recipe(female));
            final HumanSheet sheet = new Measured(figure).sheet(female ? "a woman" : "a man");
            System.out.println(sheet);
            assertTrue(figure.tall() > 150 && figure.tall() < 195, "as tall as a grown person: " + figure.tall());
            assertEquals(List.of(), sheet.problems());
            assertTrue(figure.head("foot.L").x() < 0 && figure.head("foot.R").x() > 0, "left on the left");
            assertEquals(0, figure.head("upperleg01.L").z() + figure.head("upperleg01.R").z(), 1e-9);
            assertEquals(figure.head("lowerleg01.L").y(), sheet.heights().knees(), 1e-9);
            assertTrue(figure.head("eye.L").z() > 3, "the face ahead");
            int outward = 0;
            for (int point = 0; point < figure.standard().skin(); point++) {
                final Vec3 from = figure.at(point).minus(new Vec3(figure.at(point).x() * 0.8, figure.at(point).y(),
                        0));
                outward += figure.facing(point).dot(from) > 0 ? 1 : 0;
            }
            assertTrue(outward > figure.standard().skin() * 0.7, "the skin faces outward: " + outward);
        }
        assertTrue(made.figure(new Recipe(false)).tall() > made.figure(new Recipe(true)).tall());
        assertTrue(made.figure(new Recipe(false).tall(0.9)).tall() > made.figure(new Recipe(false)).tall() + 5);
        assertThrows(IllegalArgumentException.class, () -> new Recipe(false, 0.3, 0.5, 0.5, 0.5, 0.5,
                Map.of("asian", 1.0)));
    }

    @Test
    void theSkinIsEveryFaceInThreeSortsAndStandingTheArmsHang() {
        final Figure figure = made.figure(new Recipe(true));
        final HumanSheet sheet = new Measured(figure).sheet("a woman");
        final Skinned skinned = new Skinned(figure, sheet, true);
        final List<Skinned.Part> parts = skinned.parts();
        assertEquals(3, parts.size());
        int triangles = 0;
        for (final Skinned.Part part : parts) {
            assertEquals(part.mesh().points().size(), part.follows().size(), "a following to each point");
            part.mesh().ons().forEach(on -> assertTrue(on.x() >= 0 && on.x() <= 1 && on.y() >= 0 && on.y() <= 1,
                    "a place on a skin's picture"));
            triangles += part.mesh().triangles();
        }
        final int wanted = figure.standard().faces().stream().mapToInt(face -> face.length - 2).sum();
        assertEquals(wanted, triangles);
        final Jointed joints = new Jointed(sheet);
        final List<Mat4> pose = skinned.pose(joints.bones(new Held()), false);
        assertEquals(figure.standard().bones().size(), pose.size());
        final Vec3 wrist = joints.moved(pose.get(figure.standard().bone("wrist.L")), figure.head("wrist.L"));
        assertEquals(sheet.wrists(), wrist.y(), 6, "the wrist hangs where the sheet says, but for the elbow's bend");
        assertTrue(wrist.x() < -sheet.widths().pelvis() / 2 - 3 && wrist.x() > -40, "beside the hips: " + wrist.x());
        final Vec3 knee = joints.moved(pose.get(figure.standard().bone("lowerleg01.R")),
                figure.head("lowerleg01.R"));
        assertEquals(0, knee.minus(figure.head("lowerleg01.R")).length(), 1e-9, "the legs as they stand");
    }
}
