package melons.innocent.walkers.skeleton;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Proportions;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.vulkan.space.Mat4;
import melons.innocent.walkers.proxy.Bone;
import melons.innocent.walkers.sheet.HumanSheet;

import java.util.EnumMap;
import java.util.Map;

/**
 * A person held by the engine's own simulated skeleton, the Life unit's: its proportions taken from the person's
 * sheet, so its joints are near the person's; and for any way the skeleton is held, what moves each of the proxy's
 * bones: as the skeleton's part has moved from where it is standing at rest. A person standing at rest is as the
 * skeleton at rest, their arms a little out from their sides.
 */
public final class Skeletal {

    private final Proportions proportions;
    private final Rig rest;

    /** The skeleton of whoever {@code sheet} is of. */
    public Skeletal(final HumanSheet sheet) {
        final double tall = sheet.tall();
        final double arm = sheet.lengths().upperArm() + sheet.lengths().forearm() + sheet.lengths().hand();
        final double apart = sheet.widths().shoulders() + 0.7 * sheet.thick().upperArm();
        this.proportions = new Proportions(Math.clamp(tall, 100, 230), 1,
                Math.clamp(sheet.heights().hips() / tall, 0.45, 0.62), Math.clamp(arm / tall, 0.36, 0.52),
                Math.clamp(apart / tall, 0.17, 0.27), Math.clamp(sheet.widths().hips() / tall, 0.07, 0.14));
        this.rest = new Rig(proportions, Pose.REST);
    }

    /** The skeleton's proportions. */
    public Proportions proportions() {
        return proportions;
    }

    /** What moves each of the proxy's bones, the skeleton held as {@code posed} is: centimetres, the floor at 0. */
    public Map<Bone, Mat4> bones(final Rig posed) {
        final Map<Bone, Mat4> bones = new EnumMap<>(Bone.class);
        for (final Bone bone : Bone.values()) {
            final Part part = Part.valueOf(bone.name());
            bones.put(bone, moved(rest.frame(part), posed.frame(part)));
        }
        return bones;
    }

    /** What takes whatever is fixed to a part from where the part is {@code from} to where it is {@code to}. */
    private Mat4 moved(final Rig.Frame from, final Rig.Frame to) {
        final V3 middle = to.place(from.local(V3.ZERO));
        final V3 across = to.place(from.local(V3.X)).minus(middle);
        final V3 up = to.place(from.local(V3.Y)).minus(middle);
        final V3 along = to.place(from.local(V3.Z)).minus(middle);
        return new Mat4(new double[] {
            across.x(), up.x(), along.x(), middle.x(),
            across.y(), up.y(), along.y(), middle.y(),
            across.z(), up.z(), along.z(), middle.z(),
            0, 0, 0, 1});
    }
}
