package melons.innocent.walkers.body;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * How thin a body is under each point of its skin: as an ear, a nostril's wing or a finger is, where light from
 * behind shows through red. Worked out from the skin alone: under a point the body is as thick as it is far to the
 * nearest point of the skin that faces the other way.
 *
 * <p>It is a rough figure, and meant so: it says where a glow belongs, not how flesh carries light.
 */
public final class Thin {

    /** How far through, in centimetres, a body lets no light at all; and how big the cells points are looked up by. */
    private static final double THICK = 2.2;
    /** Two points face each other's way where their facings agree less than this. */
    private static final double OPPOSED = -0.35;
    private static final long WIDE = 4096;

    private final Map<Integer, Double> thin = new HashMap<>();

    public Thin(final Figure figure) {
        final TreeSet<Integer> points = new TreeSet<>();
        figure.standard().faces().forEach(face -> {
            for (final int point : face) {
                points.add(point);
            }
        });
        final Map<Long, List<Integer>> cells = new HashMap<>();
        points.forEach(point -> cells.computeIfAbsent(cell(figure.at(point), 0, 0, 0), any -> new ArrayList<>())
                .add(point));
        points.forEach(point -> thin.put(point, 1 - Math.min(1, through(figure, cells, point) / THICK)));
    }

    /** How thin the body is under {@code point} of the standard body: nothing where thick, one where a mere skin. */
    public double of(final int point) {
        return thin.getOrDefault(point, 0.0);
    }

    private double through(final Figure figure, final Map<Long, List<Integer>> cells, final int point) {
        final Vec3 at = figure.at(point);
        final Vec3 faces = figure.facing(point);
        double nearest = THICK;
        for (int across = -1; across <= 1; across++) {
            for (int up = -1; up <= 1; up++) {
                for (int along = -1; along <= 1; along++) {
                    for (final int other : cells.getOrDefault(cell(at, across, up, along), List.of())) {
                        final Vec3 off = figure.at(other).minus(at);
                        // behind the point, and facing away from it: the far side of whatever the point is on
                        if (figure.facing(other).dot(faces) < OPPOSED && off.dot(faces) < 0) {
                            nearest = Math.min(nearest, off.length());
                        }
                    }
                }
            }
        }
        return nearest;
    }

    private long cell(final Vec3 at, final int across, final int up, final int along) {
        final long x = (long) Math.floor(at.x() / THICK) + across + WIDE / 2;
        final long y = (long) Math.floor(at.y() / THICK) + up + WIDE / 2;
        final long z = (long) Math.floor(at.z() / THICK) + along + WIDE / 2;
        return (x * WIDE + y) * WIDE + z;
    }
}
