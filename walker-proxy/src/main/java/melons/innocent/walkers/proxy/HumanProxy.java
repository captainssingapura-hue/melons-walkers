package melons.innocent.walkers.proxy;

import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Drum;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.sheet.HumanSheet;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A person's proxy: a plain figure of a score of pieces, made from their sheet and nothing else, standing upright
 * with its arms hanging. Every joint is where the sheet has it, so whatever an engine goes by is what is seen, and a
 * person can be walked, seated and run into before there is anything finer of them. No piece bends: each is of one
 * part of the body. In centimetres, its feet's middle at the frame's middle on the floor, facing the way the third
 * number grows. No card is asked.
 *
 * @param sheet the sheet it is made from
 * @param dress the plain colours it is drawn in
 */
public record HumanProxy(HumanSheet sheet, Dress dress) {

    private static final int SIDES = 8;
    private static final double SOFT = 0.12;

    /** One colour's part of it. */
    public record Part(Sort sort, Mesh mesh, Vec3 tint) {
    }

    /** All it is made of, from the feet up. */
    public List<Piece> pieces() {
        final List<Piece> all = new ArrayList<>();
        new Lower(sheet).pieces(all);
        new Upper(sheet).pieces(all);
        return List.copyOf(all);
    }

    /** Where its eyes are: midway between the two, on its face. */
    public Vec3 eyes() {
        return new Vec3(0, sheet.heights().eyes(), sheet.head().deep() / 2);
    }

    /** It as meshes, one to each sort of piece, each in its colour. */
    public List<Part> parts() {
        final Mesh box = new Cuboid(1, 1, 1).formed();
        final Mesh drum = new Drum(SIDES, SOFT).formed();
        final Map<Sort, List<Merged.Placed>> of = new EnumMap<>(Sort.class);
        for (final Piece piece : pieces()) {
            of.computeIfAbsent(piece.sort(), sort -> new ArrayList<>())
                    .add(new Merged.Placed(piece.round() ? drum : box, piece.stands()));
        }
        final List<Part> parts = new ArrayList<>();
        of.forEach((sort, placed) -> parts.add(new Part(sort, new Merged(placed).mesh(), dress.of(sort))));
        return parts;
    }
}
