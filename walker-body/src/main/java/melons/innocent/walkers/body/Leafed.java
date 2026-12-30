package melons.innocent.walkers.body;

import com.example.fxsuite.vulkan.form.Follows;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.leaf.Blade;
import melons.innocent.plants.leaf.LeafDesign;
import melons.innocent.plants.leaf.LeafSheet;
import melons.innocent.plants.leaf.Leaves;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.List;

/**
 * A person's first garment, of fig leaves: a skirt of them hung by their stalks from the top of what is always
 * covered below, overlapping all the way round, and for a woman a band of smaller ones laid round the chest, each
 * along the way round. Every leaf is pinned to a face of the standard body, so it sits where it should on anybody,
 * and follows the bones that move that face, stiff as a leaf is. The plain covering stays under them.
 *
 * @param figure the body dressed
 * @param female whether a woman's, which has the band besides
 */
public record Leafed(Figure figure, boolean female) {

    /** How finely a worn leaf is made. */
    private static final int FINE = 40;
    /** How far apart two neighbours' stalks are, of a leaf's width; and how far a leaf stands off the skin. */
    private static final double APART = 0.3;
    private static final double OFF = 0.7;
    /** How far out of the upright a hung leaf stands, degrees, so it clears the hips. */
    private static final double FLARED = 13;
    private static final double RIM = 0.3;

    /** A face of the body a leaf may be pinned to: its middle, the way it faces, and a point of it. */
    private record Pin(Vec3 at, Vec3 faces, int point) {
        double round() {
            return Math.atan2(at.x(), at.z());
        }
    }

    /** The garment as one mesh that bends, and what each of its points follows. */
    public Skinned.Part part() {
        final Covering covering = new Covering(figure.standard());
        final Forming forming = new Forming(new Vec3(0, figure.tall() / 2, 0));
        final List<Follows> follows = new ArrayList<>();
        final LeafDesign fig = new Leaves().fig();
        final LeafDesign skirt = sized(fig, 1, 1.5);
        final List<Pin> belt = rim(covering.briefs(), 1);
        final double high = belt.stream().mapToDouble(pin -> pin.at().y()).max().orElse(0);
        int hung = 0;
        for (final Pin pin : spaced(belt, skirt.sheet().wide() * APART)) {
            final Vec3 out = new Vec3(pin.faces().x(), 0, pin.faces().z()).unit();
            final double flared = Math.toRadians(FLARED);
            final Vec3 down = new Vec3(0, -Math.cos(flared), 0).plus(out.times(Math.sin(flared)));
            final Vec3 faces = out.times(Math.cos(flared)).plus(new Vec3(0, Math.sin(flared), 0));
            final Vec3 from = new Vec3(pin.at().x(), high, pin.at().z()).plus(out.times(OFF + OFF * (hung++ % 2)));
            laid(forming, follows, skirt, from, down, faces, pin.point());
        }
        if (female) {
            final LeafDesign small = sized(fig, 0.6, 0.5);
            final List<Pin> round = new ArrayList<>(spaced(rim(covering.band(), 0.25), small.sheet().tall() * 0.42));
            round.addAll(spaced(rim(covering.band(), 0.75), small.sheet().tall() * 0.42));
            int lying = 0;
            for (final Pin pin : round) {
                final Vec3 way = new Vec3(0, 1, 0).cross(pin.faces()).unit();
                final Vec3 faces = pin.faces().minus(way.times(pin.faces().dot(way))).unit();
                final double half = small.sheet().stalk() + small.sheet().tall() / 2;
                laid(forming, follows, small, pin.at().plus(faces.times(OFF + OFF * (lying++ % 2)))
                        .minus(way.times(half)), way, faces, pin.point());
            }
        }
        return new Skinned.Part(melons.innocent.walkers.proxy.Sort.BOTTOM, forming.formed(), follows);
    }

    /** The fig's leaf {@code times} as large, on a stalk so long. */
    private LeafDesign sized(final LeafDesign fig, final double times, final double stalk) {
        final LeafSheet sheet = fig.sheet();
        return new LeafDesign(new LeafSheet(sheet.name(), sheet.kind(), sheet.tall() * times, sheet.wide() * times,
                stalk, sheet.tint()), fig.outline(), fig.curl());
    }

    /**
     * The faces of {@code covered} a leaf may be pinned to: those about so far {@code up} it, from nothing at its
     * foot to one at its top; on the body as made.
     */
    private List<Pin> rim(final BitSet covered, final double up) {
        final Standard standard = figure.standard();
        double low = Double.MAX_VALUE;
        double high = -Double.MAX_VALUE;
        for (int face = covered.nextSetBit(0); face >= 0; face = covered.nextSetBit(face + 1)) {
            low = Math.min(low, up(face));
            high = Math.max(high, up(face));
        }
        final double about = low + up * (high - low);
        final List<Pin> pins = new ArrayList<>();
        for (int face = covered.nextSetBit(0); face >= 0; face = covered.nextSetBit(face + 1)) {
            if (Math.abs(up(face) - about) <= RIM) {
                Vec3 at = new Vec3(0, 0, 0);
                Vec3 faces = new Vec3(0, 0, 0);
                final int[] points = standard.faces().get(face);
                for (final int point : points) {
                    at = at.plus(figure.at(point).times(1.0 / points.length));
                    faces = faces.plus(figure.facing(point));
                }
                pins.add(new Pin(at, faces.unit(), points[0]));
            }
        }
        pins.sort(Comparator.comparingDouble(Pin::round));
        return pins;
    }

    /** How high a face's middle is on the standard body. */
    private double up(final int face) {
        final int[] points = figure.standard().faces().get(face);
        double sum = 0;
        for (final int point : points) {
            sum += figure.standard().at(point, 1) / points.length;
        }
        return sum;
    }

    /** Of {@code pins}, going round, those some {@code apart} centimetres from one to the next. */
    private List<Pin> spaced(final List<Pin> pins, final double apart) {
        if (pins.isEmpty()) {
            return pins;
        }
        final double out = pins.stream().mapToDouble(pin -> Math.hypot(pin.at().x(), pin.at().z())).average()
                .orElse(1);
        final int many = (int) Math.ceil(2 * Math.PI * out / apart);
        final List<Pin> chosen = new ArrayList<>();
        for (int one = 0; one < many; one++) {
            final double wanted = -Math.PI + 2 * Math.PI * (one + 0.5) / many;
            Pin nearest = pins.getFirst();
            for (final Pin pin : pins) {
                nearest = Math.abs(pin.round() - wanted) < Math.abs(nearest.round() - wanted) ? pin : nearest;
            }
            chosen.add(nearest);
        }
        return chosen;
    }

    /**
     * A leaf of {@code design} added, its stalk's foot at {@code from}, running the way {@code along}, its upper side
     * facing {@code faces}, following what moves the body's point {@code point}.
     */
    private void laid(final Forming forming, final List<Follows> follows, final LeafDesign design, final Vec3 from,
                      final Vec3 along, final Vec3 faces, final int point) {
        final Mesh leaf = new Blade(design).formed(FINE);
        final Vec3 across = along.cross(faces);
        final Follows its = follows(point);
        final int first = follows.size();
        for (int corner = 0; corner < leaf.points().size(); corner++) {
            final Vec3 at = leaf.points().get(corner);
            final Vec3 facing = leaf.facings().get(corner);
            forming.point(from.plus(across.times(at.x())).plus(along.times(at.y())).plus(faces.times(at.z())),
                    across.times(facing.x()).plus(along.times(facing.y())).plus(faces.times(facing.z())),
                    leaf.ons().get(corner));
            follows.add(its);
        }
        for (int corner = 0; corner + 2 < leaf.corners().size(); corner += 3) {
            forming.triangle(first + leaf.corners().get(corner), first + leaf.corners().get(corner + 1),
                    first + leaf.corners().get(corner + 2));
        }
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
}
