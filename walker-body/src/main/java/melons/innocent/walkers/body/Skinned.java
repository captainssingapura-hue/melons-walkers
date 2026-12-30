package melons.innocent.walkers.body;

import com.example.fxsuite.vulkan.form.Follows;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.proxy.Bone;
import melons.innocent.walkers.proxy.Sort;
import melons.innocent.walkers.sheet.HumanSheet;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A made body's skin as meshes that bend, and how its bones are moved when the person holds themselves some way.
 * The skin is in three sorts, each one plain colour: bare skin, and what is painted on it for a vest and for shorts,
 * the same skin and no cloth. Every point follows the bones of the standard body that move it; and each of those is
 * moved as the bone of the person's proxy it goes with, the arms first let hang as a person standing has them.
 *
 * @param figure the body
 * @param sheet  its sheet, which says where its vest and shorts end
 */
public record Skinned(Figure figure, HumanSheet sheet) {

    private static final double TINY = 0.001;

    /**
     * One sort of the skin.
     *
     * @param sort    which, for its colour
     * @param mesh    it, standing as the standard body does
     * @param follows what each of its points follows, in their order
     */
    public record Part(Sort sort, Mesh mesh, List<Follows> follows) {
    }

    /** The skin, a mesh a sort. */
    public List<Part> parts() {
        final Measured measured = new Measured(figure);
        final Map<Sort, Forming> forming = new EnumMap<>(Sort.class);
        final Map<Sort, Map<Integer, Integer>> placed = new EnumMap<>(Sort.class);
        final Map<Sort, List<Follows>> following = new EnumMap<>(Sort.class);
        for (final int[] face : figure.standard().faces()) {
            final Sort sort = sort(face, measured);
            final Forming into = forming.computeIfAbsent(sort, any -> new Forming(new Vec3(0, figure.tall() / 2, 0)));
            final Map<Integer, Integer> known = placed.computeIfAbsent(sort, any -> new HashMap<>());
            final List<Follows> its = following.computeIfAbsent(sort, any -> new ArrayList<>());
            final int[] corners = new int[face.length];
            for (int corner = 0; corner < face.length; corner++) {
                final int point = face[corner];
                corners[corner] = known.computeIfAbsent(point, any -> {
                    its.add(follows(point));
                    return into.point(figure.at(point), figure.facing(point), figure.at(point));
                });
            }
            for (int corner = 1; corner + 1 < corners.length; corner++) {
                into.faced(corners[0], corners[corner], corners[corner + 1]);
            }
        }
        final List<Part> parts = new ArrayList<>();
        forming.forEach((sort, formed) -> parts.add(new Part(sort, formed.formed(), following.get(sort))));
        return parts;
    }

    private Follows follows(final int point) {
        final List<Integer> bones = new ArrayList<>();
        final List<Double> shares = new ArrayList<>();
        for (int which = 0; which < figure.standard().moving(point).length; which++) {
            bones.add(figure.standard().moving(point)[which]);
            shares.add(figure.standard().shares(point)[which]);
        }
        return new Follows(bones, shares);
    }

    /** Which sort a face of the skin is: shorts from the waist to the middle of the thighs, a vest over the trunk. */
    private Sort sort(final int[] face, final Measured measured) {
        double high = 0;
        for (final int point : face) {
            high += figure.at(point).y() / face.length;
        }
        final Bone bone = measured.by(face[0]);
        final double hips = sheet.heights().hips();
        final double belt = hips + 0.2 * (sheet.heights().shoulders() - hips);
        final boolean trunk = bone == Bone.PELVIS || bone == Bone.CHEST;
        final boolean thigh = bone == Bone.LEFT_THIGH || bone == Bone.RIGHT_THIGH;
        if ((trunk || thigh) && high < belt && high > (hips + sheet.heights().knees()) / 2) {
            return Sort.BOTTOM;
        }
        return trunk && high >= belt ? Sort.TOP : Sort.SKIN;
    }

    /**
     * Every bone of the standard body, in their order, moved as {@code held} moves the proxy's bone it goes with;
     * the head drawn in to nothing where it is to be left out.
     */
    public List<Mat4> pose(final Map<Bone, Mat4> held, final boolean headless) {
        final Bound bound = new Bound();
        final Mat4 left = hung("upperarm01.L", "wrist.L");
        final Mat4 right = hung("upperarm01.R", "wrist.R");
        final Vec3 neck = new Vec3(0, sheet.heights().neck(), 0);
        final Mat4 gone = new Mat4(neck).times(new Sized(TINY).matrix()).times(new Mat4(neck.times(-1)));
        final List<Mat4> pose = new ArrayList<>();
        for (final String name : figure.standard().bones()) {
            final Bone by = bound.by(name);
            final Mat4 moved = held.get(by);
            if (bound.ofAnArm(by)) {
                pose.add(moved.times(by == Bone.LEFT_UPPER_ARM || by == Bone.LEFT_FOREARM ? left : right));
            } else {
                pose.add(headless && by == Bone.HEAD ? moved.times(gone) : moved);
            }
        }
        return pose;
    }

    /** What turns an arm, held out as the standard body holds it, about its shoulder to hang straight down. */
    private Mat4 hung(final String shoulder, final String wrist) {
        final Vec3 from = figure.head(shoulder);
        final Vec3 along = figure.head(wrist).minus(from).unit();
        final Vec3 down = new Vec3(0, -1, 0);
        final Vec3 about = along.cross(down);
        if (about.length() < 1e-9) {
            return new Mat4();
        }
        return new Turned(about, Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, along.dot(down))))))
                .matrix(from);
    }
}
