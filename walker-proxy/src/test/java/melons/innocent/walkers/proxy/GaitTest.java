package melons.innocent.walkers.proxy;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.sheet.HumanSheet;
import melons.innocent.walkers.sheet.Usual;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A person held by the simple gait and set down, with no card. Standing still they are as their sheet has them; a hip
 * swung forward carries its foot ahead and up; all through a stride, walking and running, the lower sole is on the
 * floor, the legs go opposite ways, each arm goes against its own leg, and the feet part by about a step; seated,
 * the hips are on the seat with the knees ahead and the feet under them; lying, they are on their back with the head
 * ahead.
 */
class GaitTest {

    private final List<HumanSheet> both = List.of(new Usual().woman(), new Usual().man());

    @Test
    void standingStillTheyAreAsTheirSheetHasThemAndASwungHipCarriesItsFootAheadAndUp() {
        for (final HumanSheet sheet : both) {
            final Jointed joints = new Jointed(sheet);
            final Map<Bone, Mat4> still = new Posed(sheet, new Gait(sheet).walking(0.3, 0)).onFeet(0, 0);
            for (final Bone bone : Bone.values()) {
                final Vec3 spot = new Vec3(7, 90, 3);
                final Vec3 moved = joints.moved(still.get(bone), spot);
                assertEquals(0, moved.minus(spot).length(), 1e-9, bone + " is not moved");
            }
            final Held swung = new Held(0, 0, 0, new Limbs(30, 0, 0, 0), new Limbs(0, 0, 0, 0));
            final Vec3 ankle = joints.moved(joints.bones(swung).get(Bone.LEFT_FOOT), joints.ankle(-1));
            assertTrue(ankle.z() > 30, "the foot ahead: " + ankle.z());
            assertTrue(ankle.y() > sheet.heights().ankles() + 5, "and up");
        }
    }

    @Test
    void throughAStrideTheLowerSoleIsOnTheFloorAndArmsGoAgainstTheirLegs() {
        for (final HumanSheet sheet : both) {
            final Jointed joints = new Jointed(sheet);
            final Gait gait = new Gait(sheet);
            for (final double speed : new double[] {300 * sheet.tall() / 188, 760 * sheet.tall() / 188}) {
                double widest = 0;
                for (int at = 0; at < 48; at++) {
                    final Map<Bone, Mat4> bones = new Posed(sheet, gait.walking(at / 48.0, speed)).onFeet(0, 0);
                    final Vec3 left = joints.moved(bones.get(Bone.LEFT_FOOT), joints.ankle(-1));
                    final Vec3 right = joints.moved(bones.get(Bone.RIGHT_FOOT), joints.ankle(1));
                    assertEquals(sheet.heights().ankles(), Math.min(left.y(), right.y()), 1e-9, "a sole down");
                    final Vec3 hand = joints.moved(bones.get(Bone.LEFT_FOREARM), new Vec3(joints.shoulder(-1).x(),
                            sheet.wrists(), 0));
                    final Vec3 thigh = joints.moved(bones.get(Bone.LEFT_THIGH), new Vec3(joints.ankle(-1).x(),
                            sheet.heights().knees(), 0));
                    final Vec3 other = joints.moved(bones.get(Bone.RIGHT_THIGH), new Vec3(joints.ankle(1).x(),
                            sheet.heights().knees(), 0));
                    assertTrue(thigh.z() * other.z() <= 1e-9, "the legs go opposite ways");
                    if (Math.abs(thigh.z()) > 3) {
                        final double elbow = joints.moved(bones.get(Bone.LEFT_UPPER_ARM), new Vec3(
                                joints.shoulder(-1).x(), sheet.heights().shoulders() - sheet.lengths().upperArm(),
                                0)).z();
                        assertTrue(elbow * thigh.z() < 0, "an arm against its leg at " + at);
                        assertTrue(hand.y() < sheet.heights().shoulders(), "its hand under its shoulder");
                    }
                    widest = Math.max(widest, Math.abs(left.z() - right.z()));
                }
                final double step = sheet.biped().stride(gait.pace(speed)) / 2;
                assertEquals(step, widest, step * 0.2, "the feet part by about a step at " + speed);
            }
        }
    }

    @Test
    void seatedTheHipsAreOnTheSeatAndLyingTheyAreOnTheirBackWithTheHeadAhead() {
        for (final HumanSheet sheet : both) {
            final Jointed joints = new Jointed(sheet);
            final Map<Bone, Mat4> seated = new Posed(sheet, new Gait(sheet).seated()).seated();
            final Vec3 hip = joints.moved(seated.get(Bone.PELVIS), new Vec3(0, sheet.heights().hips(), 0));
            final Vec3 knee = joints.moved(seated.get(Bone.LEFT_THIGH), new Vec3(0, sheet.heights().knees(), 0));
            final Vec3 ankle = joints.moved(seated.get(Bone.LEFT_FOOT), joints.ankle(-1));
            assertEquals(sheet.thick().thigh() / 2, hip.y(), 1e-9, "the hips half a thigh over the seat");
            assertEquals(hip.y(), knee.y(), 1e-6, "the thighs level");
            assertTrue(knee.z() > hip.z() + 30, "the knees ahead");
            assertEquals(knee.z(), ankle.z(), 1e-6, "the shins hanging");
            assertTrue(ankle.y() < knee.y() - 30, "the feet under the knees");
            final Map<Bone, Mat4> lying = new Posed(sheet, new Held()).lying();
            final Vec3 crown = joints.moved(lying.get(Bone.HEAD), new Vec3(0, sheet.tall(), 0));
            final Vec3 nose = joints.moved(lying.get(Bone.HEAD), new Vec3(0, sheet.heights().eyes(),
                    sheet.head().deep() / 2));
            final Vec3 back = joints.moved(lying.get(Bone.CHEST), new Vec3(0, sheet.heights().shoulders(),
                    -sheet.widths().chestDeep() / 2));
            assertTrue(crown.z() > 50 && Math.abs(crown.x()) < 1e-9, "the head ahead");
            assertTrue(nose.y() > 5, "face up");
            assertEquals(0, back.y(), 1e-9, "the back on what it lies on");
        }
    }
}
