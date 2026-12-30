package melons.innocent.walkers.proxy;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.sheet.HumanSheet;

import java.util.EnumMap;
import java.util.Map;

/**
 * A person's joints, where their sheet has them, and what each bone is moved by when they hold themselves some way:
 * a matrix a bone, taking a spot of the person standing to where it is then. In the person's own frame, in
 * centimetres: across to their right, up, ahead; the hips kept where they stand, so nothing is yet set on the floor.
 *
 * @param sheet whose joints
 */
public record Jointed(HumanSheet sheet) {

    private static final double BELT = 0.3;
    private static final double OUT = 0.35;

    /** Every bone as {@code held} moves it. */
    public Map<Bone, Mat4> bones(final Held held) {
        final Map<Bone, Mat4> all = new EnumMap<>(Bone.class);
        final HumanSheet.Heights high = sheet.heights();
        final Mat4 root = pitched(held.tilt(), new Vec3(0, high.hips(), 0));
        final double belt = high.hips() + BELT * (high.shoulders() - high.hips());
        final Mat4 chest = root.times(pitched(held.lean(), new Vec3(0, belt, 0)));
        all.put(Bone.PELVIS, root);
        all.put(Bone.CHEST, chest);
        all.put(Bone.HEAD, chest.times(new Turned(new Vec3(0, 1, 0), held.look()).matrix(new Vec3(0, high.neck(),
                0))));
        leg(all, root, held.left(), -1, Bone.LEFT_THIGH, Bone.LEFT_SHIN, Bone.LEFT_FOOT);
        leg(all, root, held.right(), 1, Bone.RIGHT_THIGH, Bone.RIGHT_SHIN, Bone.RIGHT_FOOT);
        arm(all, chest, held.left(), -1, Bone.LEFT_UPPER_ARM, Bone.LEFT_FOREARM);
        arm(all, chest, held.right(), 1, Bone.RIGHT_UPPER_ARM, Bone.RIGHT_FOREARM);
        return all;
    }

    /** Where the ankle of the side {@code side} is, standing: less than nothing the left. */
    public Vec3 ankle(final int side) {
        return new Vec3(side * sheet.widths().hips() / 2, sheet.heights().ankles(), 0);
    }

    /** Where the shoulder's joint of that side is, standing. */
    public Vec3 shoulder(final int side) {
        return new Vec3(side * (sheet.widths().shoulders() / 2 + sheet.thick().upperArm() * OUT),
                sheet.heights().shoulders(), 0);
    }

    /** Where {@code spot} of the person standing is, moved by {@code by}. */
    public Vec3 moved(final Mat4 by, final Vec3 spot) {
        return new Vec3(row(by, 0, spot), row(by, 1, spot), row(by, 2, spot));
    }

    private double row(final Mat4 by, final int row, final Vec3 spot) {
        return by.at(row, 0) * spot.x() + by.at(row, 1) * spot.y() + by.at(row, 2) * spot.z() + by.at(row, 3);
    }

    private void leg(final Map<Bone, Mat4> all, final Mat4 root, final Limbs held, final int side, final Bone thigh,
                     final Bone shin, final Bone foot) {
        final double across = side * sheet.widths().hips() / 2;
        final Mat4 upper = root.times(pitched(held.hip(), new Vec3(across, sheet.heights().hips(), 0)));
        final Mat4 lower = upper.times(pitched(-held.knee(), new Vec3(across, sheet.heights().knees(), 0)));
        all.put(thigh, upper);
        all.put(shin, lower);
        // the sole is kept as the hips lie, whatever the leg does
        all.put(foot, lower.times(pitched(held.knee() - held.hip(), ankle(side))));
    }

    private void arm(final Map<Bone, Mat4> all, final Mat4 chest, final Limbs held, final int side, final Bone upper,
                     final Bone fore) {
        final Vec3 joint = shoulder(side);
        final Mat4 swung = chest.times(pitched(held.shoulder(), joint));
        all.put(upper, swung);
        all.put(fore, swung.times(pitched(held.elbow(), new Vec3(joint.x(), joint.y() - sheet.lengths().upperArm(),
                0))));
    }

    /** A turn about the way across through {@code pivot} that swings what hangs under it forward by so much. */
    private Mat4 pitched(final double degrees, final Vec3 pivot) {
        return new Turned(new Vec3(1, 0, 0), -degrees).matrix(pivot);
    }
}
