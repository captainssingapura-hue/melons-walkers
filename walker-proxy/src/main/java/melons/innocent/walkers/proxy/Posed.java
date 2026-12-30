package melons.innocent.walkers.proxy;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.sheet.HumanSheet;

import java.util.EnumMap;
import java.util.Map;

/**
 * A person holding themselves some way and set down: every bone's matrix in the frame of where they are. On their
 * feet, the lower sole is on its ground; seated, the hips are at the frame's middle on the seat, facing ahead; lying,
 * the middle of the back is there, face up, the head toward ahead.
 *
 * @param sheet whose
 * @param held  how they hold themselves
 */
public record Posed(HumanSheet sheet, Held held) {

    /** On their feet, the ground under the left foot and the right so much higher than under their middle. */
    public Map<Bone, Mat4> onFeet(final double left, final double right) {
        final Jointed joints = new Jointed(sheet);
        final Map<Bone, Mat4> loose = joints.bones(held);
        final double ankles = sheet.heights().ankles();
        final double leftSole = joints.moved(loose.get(Bone.LEFT_FOOT), joints.ankle(-1)).y() - ankles - left;
        final double rightSole = joints.moved(loose.get(Bone.RIGHT_FOOT), joints.ankle(1)).y() - ankles - right;
        return set(loose, new Mat4(new Vec3(0, -Math.min(leftSole, rightSole), 0)));
    }

    /** Off the ground: as they hold themselves, their feet's middle where it would be standing. */
    public Map<Bone, Mat4> aloft() {
        return new Jointed(sheet).bones(held);
    }

    /** Seated, the hips on the seat at the frame's middle. */
    public Map<Bone, Mat4> seated() {
        final double under = sheet.heights().hips() - sheet.thick().thigh() / 2;
        return set(new Jointed(sheet).bones(held), new Mat4(new Vec3(0, -under, sheet.widths().pelvisDeep() / 2)));
    }

    /** Lying on the back, its middle at the frame's middle, the head toward ahead. */
    public Map<Bone, Mat4> lying() {
        final double middle = (sheet.heights().hips() + sheet.heights().shoulders()) / 2;
        final double back = sheet.widths().chestDeep() / 2;
        // half a turn about the line between up and ahead lays what stood on its back, its head ahead
        final Mat4 laid = new Mat4(new Vec3(0, back, -middle)).times(new Turned(new Vec3(0, 1, 1), 180).matrix());
        return set(new Jointed(sheet).bones(held), laid);
    }

    private Map<Bone, Mat4> set(final Map<Bone, Mat4> loose, final Mat4 by) {
        final Map<Bone, Mat4> all = new EnumMap<>(Bone.class);
        loose.forEach((bone, moved) -> all.put(bone, by.times(moved)));
        return all;
    }
}
