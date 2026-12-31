package melons.innocent.walkers.body;

import com.example.fxsuite.vulkan.form.Follows;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.proxy.Sort;
import melons.innocent.walkers.seed.Seed;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Something of the seed's that is fitted to the standard body, on a body as made: eyes, brows, lashes, a head of
 * hair. Its fitting file says where each of its points lies by three points of the body and a little off them, so
 * it sits right on anybody; each of its points follows the bones that move those three. A point says where on its
 * own picture it is, across and then up.
 *
 * @param figure the body it is fitted to
 * @param seed   where its files are
 * @param folder which it is, by its folder in the seed
 */
public record Fitted(Figure figure, Seed seed, String folder) {

    private static final int MOST = 4;

    /** It as a mesh that bends, of {@code sort}; with a back to every face where it is seen from {@code both} sides. */
    public Skinned.Part part(final Sort sort, final boolean both) {
        final List<Vec3> placed = new ArrayList<>();
        final List<Follows> followed = new ArrayList<>();
        fitted(placed, followed);
        final List<double[]> places = new ArrayList<>();
        final List<int[][]> faces = new ArrayList<>();
        for (final String[] row : seed.rows(folder + "/shape.obj")) {
            if (row[0].equals("vt")) {
                places.add(new double[] {Double.parseDouble(row[1]), Double.parseDouble(row[2])});
            } else if (row[0].equals("f")) {
                faces.add(face(row));
            }
        }
        final Vec3[] facings = faced(placed, faces);
        // a point says, third, how high in the piece it is: nothing at its foot, one at its top
        final double foot = placed.stream().mapToDouble(Vec3::y).min().orElse(0);
        final double tall = Math.max(1e-9, placed.stream().mapToDouble(Vec3::y).max().orElse(1) - foot);
        final Forming forming = new Forming(new Vec3(0, figure.tall(), 0));
        final List<Follows> follows = new ArrayList<>();
        for (int side = 0; side < (both ? 2 : 1); side++) {
            final Map<Long, Integer> known = new HashMap<>();
            for (final int[][] face : faces) {
                final int[] corners = new int[face.length];
                for (int corner = 0; corner < face.length; corner++) {
                    final int point = face[corner][0];
                    final double[] place = places.isEmpty() ? new double[] {0, 0} : places.get(face[corner][1]);
                    final Vec3 facing = facings[point].times(side == 0 ? 1 : -1);
                    corners[corner] = known.computeIfAbsent(point * (1L << 24) + face[corner][1], any -> {
                        follows.add(followed.get(point));
                        return forming.point(placed.get(point), facing, new Vec3(place[0], place[1],
                                (placed.get(point).y() - foot) / tall));
                    });
                }
                for (int corner = 1; corner + 1 < corners.length; corner++) {
                    forming.faced(corners[0], corners[corner], corners[corner + 1]);
                }
            }
        }
        return new Skinned.Part(sort, forming.formed(), follows);
    }

    /** Each of its points where the body puts it, and what it follows, from its fitting file. */
    private void fitted(final List<Vec3> placed, final List<Follows> followed) {
        final double[] scale = {1, 1, 1};
        boolean points = false;
        for (final String[] row : seed.rows(folder + "/fit.txt")) {
            if (row[0].equals("verts")) {
                points = true;
            } else if (!points && row[0].endsWith("_scale")) {
                final int way = row[0].charAt(0) - 'x';
                final Vec3 across = figure.at(Integer.parseInt(row[1])).minus(figure.at(Integer.parseInt(row[2])));
                final double far = way == 0 ? across.x() : way == 1 ? across.y() : across.z();
                scale[way] = Math.abs(far) / Double.parseDouble(row[3]);
            } else if (points && row.length == 1) {
                final int on = Integer.parseInt(row[0]);
                placed.add(figure.at(on));
                followed.add(follows(new int[] {on}, new double[] {1}));
            } else if (points && row.length >= 9) {
                final int[] on = new int[3];
                final double[] share = new double[3];
                Vec3 at = new Vec3(0, 0, 0);
                for (int which = 0; which < 3; which++) {
                    on[which] = Integer.parseInt(row[which]);
                    share[which] = Double.parseDouble(row[3 + which]);
                    at = at.plus(figure.at(on[which]).times(share[which]));
                }
                // the seed's across is to the left, a body's here to the right: what is off across is turned over
                placed.add(at.plus(new Vec3(-Double.parseDouble(row[6]) * scale[0],
                        Double.parseDouble(row[7]) * scale[1], Double.parseDouble(row[8]) * scale[2])));
                followed.add(follows(on, share));
            }
        }
    }

    /** What a point follows that lies by the body's points {@code on}, each by its {@code share}. */
    private Follows follows(final int[] on, final double[] share) {
        final Map<Integer, Double> all = new HashMap<>();
        for (int which = 0; which < on.length; which++) {
            final int[] bones = figure.standard().moving(on[which]);
            for (int bone = 0; bone < bones.length; bone++) {
                all.merge(bones[bone], Math.max(0, share[which]) * figure.standard().shares(on[which])[bone],
                        Double::sum);
            }
        }
        if (all.isEmpty()) {
            // by points no bone moves, which only show where something belongs: it goes with the head
            return new Follows(figure.standard().bone("head"));
        }
        final List<Map.Entry<Integer, Double>> strongest = new ArrayList<>(all.entrySet());
        strongest.sort((one, other) -> Double.compare(other.getValue(), one.getValue()));
        final List<Integer> bones = new ArrayList<>();
        final List<Double> shares = new ArrayList<>();
        double sum = 0;
        for (final Map.Entry<Integer, Double> one : strongest.subList(0, Math.min(MOST, strongest.size()))) {
            sum += one.getValue();
        }
        for (final Map.Entry<Integer, Double> one : strongest.subList(0, Math.min(MOST, strongest.size()))) {
            bones.add(one.getKey());
            shares.add(sum > 0 ? one.getValue() / sum : 1.0 / Math.min(MOST, strongest.size()));
        }
        return new Follows(bones, shares);
    }

    /** A face's corners, each a point and its place on the picture, from "f 1/1 2/2 3/3", which counts from one. */
    private int[][] face(final String[] row) {
        final int[][] face = new int[row.length - 1][2];
        for (int corner = 1; corner < row.length; corner++) {
            final int stroke = row[corner].indexOf('/');
            final int next = stroke < 0 ? -1 : row[corner].indexOf('/', stroke + 1);
            face[corner - 1][0] = Integer.parseInt(stroke < 0 ? row[corner] : row[corner].substring(0, stroke)) - 1;
            face[corner - 1][1] = stroke < 0 ? 0 : Integer.parseInt(next < 0 ? row[corner].substring(stroke + 1)
                    : row[corner].substring(stroke + 1, next)) - 1;
        }
        return face;
    }

    /** Which way each point faces: its faces' own facings, each by how large it is, added up. */
    private Vec3[] faced(final List<Vec3> placed, final List<int[][]> faces) {
        final Vec3[] sums = new Vec3[placed.size()];
        java.util.Arrays.fill(sums, new Vec3(0, 0, 0));
        for (final int[][] face : faces) {
            Vec3 across = new Vec3(0, 0, 0);
            for (int corner = 1; corner + 1 < face.length; corner++) {
                // turned over from the seed's frame, a face goes round the other way
                across = across.plus(placed.get(face[corner + 1][0]).minus(placed.get(face[0][0]))
                        .cross(placed.get(face[corner][0]).minus(placed.get(face[0][0]))));
            }
            for (final int[] corner : face) {
                sums[corner[0]] = sums[corner[0]].plus(across);
            }
        }
        for (int point = 0; point < sums.length; point++) {
            sums[point] = sums[point].length() > 0 ? sums[point].unit() : new Vec3(0, 1, 0);
        }
        return sums;
    }
}
