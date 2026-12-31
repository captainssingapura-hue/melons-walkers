package melons.innocent.walkers.walk;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flier;
import com.example.fxsuite.vulkan.flight.Reposed;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.proxy.Bone;
import melons.innocent.walkers.sheet.HumanSheet;
import melons.innocent.walkers.skeleton.Postured;
import melons.innocent.walkers.skeleton.Skeletal;
import melons.innocent.walkers.skeleton.Walk;

import java.util.Map;
import java.util.Optional;

/**
 * A person as a flight has them, held by the skeleton: where they stand, and how each bone is moved. On their feet
 * they walk by their walk, their stride carried on by how far they have gone; in the air and on jets, seated and
 * lying, they hold themselves as the skeleton does for each. Their feet are not planted, and they stand on level
 * ground whatever is under each foot.
 *
 * <p>How far through its stride it is, it keeps; nothing else from one picture to the next.
 */
final class Carried {

    /** How tall the figure is that a flight's size is a share of. */
    private static final double FULL = 188;
    /** How high a seat's own place is over where the hips rest, and how thick a body is through its back. */
    private static final double SEATED = 10;
    private static final double BACK = 11;
    private static final double MIDDLE = 8;

    private final HumanSheet sheet;
    private final Skeletal skeletal;
    private final Postured postured;
    private double stride;
    private double walked = Double.NaN;

    /** Whoever {@code sheet} is of, walking by {@code walk}. */
    Carried(final HumanSheet sheet, final Walk walk) {
        this.sheet = sheet;
        this.skeletal = new Skeletal(sheet);
        this.postured = new Postured(skeletal, walk);
    }

    /** How big the engines that move them are to take them, of their full size: as tall as their sheet says. */
    double share() {
        return sheet.tall() / FULL;
    }

    /** How big they are drawn, of their own size. */
    double scale(final Flier flier) {
        return flier.scale() * FULL / sheet.tall();
    }

    /** The skeleton as {@code flier} has them. */
    private Rig rig(final Flier flier) {
        final Optional<Reposed> reposed = flier.ground().reposed();
        if (reposed.isPresent()) {
            return postured.resting(reposed.get().lying(), reposed.get().look());
        }
        final Aloft shown = flier.shown();
        final double speed = Math.hypot(shown.going().x(), shown.going().z()) / scale(flier);
        if (!flier.ground().afoot()) {
            return postured.aloft(shown.thrust() > 0, speed);
        }
        final double gone = flier.ground().strode() / scale(flier);
        stride += Double.isNaN(walked) || gone < walked ? 0 : postured.turns(gone - walked, speed);
        walked = gone;
        return postured.walking(stride, speed);
    }

    /**
     * Where they stand and how each bone is moved, as {@code flier} has them: what takes their own frame, at their
     * own size, to the world; and each bone in that frame.
     */
    Held held(final Flier flier) {
        final Rig rig = rig(flier);
        final Mat4 sized = new Sized(scale(flier)).matrix();
        final Optional<Reposed> reposed = flier.ground().reposed();
        if (reposed.isEmpty()) {
            final Aloft shown = flier.shown();
            return new Held(new Mat4(shown.feet()).times(new Turned(new Vec3(0, 1, 0), shown.yaw()).matrix())
                    .times(sized), skeletal.bones(rig));
        }
        final V3 pelvis = rig.frame(Part.PELVIS).at();
        final Mat4 placed = reposed.get().at().times(sized);
        if (!reposed.get().lying()) {
            return new Held(placed.times(new Mat4(new Vec3(-pelvis.x(), SEATED - pelvis.y(), -pelvis.z()))),
                    skeletal.bones(rig));
        }
        // turned onto their back, their head toward ahead, and lifted by as much as they are thick through the back
        return new Held(placed.times(new Mat4(new Vec3(0, BACK, 0))).times(new Turned(new Vec3(0, 1, 0), 180)
                .matrix()).times(new Turned(new Vec3(1, 0, 0), -90).matrix()).times(new Mat4(new Vec3(-pelvis.x(),
                        -pelvis.y() - MIDDLE, -pelvis.z()))), skeletal.bones(rig));
    }

    /**
     * A person as they are held.
     *
     * @param stands what takes their own frame, at their own size, to the world
     * @param bones  what moves each bone, in their own frame
     */
    record Held(Mat4 stands, Map<Bone, Mat4> bones) {
    }
}
