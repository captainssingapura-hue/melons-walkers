package melons.innocent.walkers.proxy;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.sheet.HumanSheet;
import melons.innocent.walkers.sheet.Usual;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A proxy against the sheet it is made from, with no card. It stands on the floor and is as tall as the sheet says;
 * each joint is where the sheet has it, a shin ending at the knee and a thigh at the hip, an upper arm at the elbow
 * and a hand hanging from the wrist; its eyes are at the sheet's height, on its face; it is the same either side;
 * and its meshes are one to each sort of piece, each in its dress's colour.
 */
class HumanProxyTest {

    private final Dress dress = new Dress(new Vec3(0.8, 0.6, 0.5), new Vec3(0.1, 0.08, 0.06));

    @Test
    void itStandsOnTheFloorAsTallAsItsSheetSaysWithEachJointWhereTheSheetHasIt() {
        for (final HumanSheet sheet : List.of(new Usual().woman(), new Usual().man())) {
            final HumanProxy proxy = new HumanProxy(sheet, dress);
            final Map<String, Piece> named = proxy.pieces().stream()
                    .collect(Collectors.toMap(Piece::name, Function.identity()));
            assertEquals(0, proxy.pieces().stream().mapToDouble(Piece::foot).min().orElseThrow(), 1e-9, "on the floor");
            assertEquals(sheet.tall(), proxy.pieces().stream().mapToDouble(Piece::top).max().orElseThrow(), 1e-9);
            assertEquals(sheet.heights().ankles(), named.get("left shin").foot(), 1e-9);
            assertEquals(sheet.heights().knees(), named.get("left shin").top(), 1e-9);
            assertEquals(sheet.heights().knees(), named.get("right thigh").foot(), 1e-9);
            assertEquals(sheet.heights().hips(), named.get("right thigh").top(), 1e-9);
            assertEquals(sheet.heights().shoulders() - sheet.lengths().upperArm(),
                    named.get("left upper arm").foot(), 1e-9, "the elbow");
            assertEquals(sheet.wrists(), named.get("left hand").top(), 1e-9, "the wrist");
            assertEquals(sheet.widths().hips(), named.get("right thigh").middle().x()
                    - named.get("left thigh").middle().x(), 1e-9, "the hips' joints apart");
            assertEquals(sheet.heights().eyes(), proxy.eyes().y(), 1e-9);
            assertEquals(sheet.heights().eyes(), named.get("left eye").middle().y(), 1e-9);
            assertTrue(proxy.eyes().z() > 0, "its eyes on its face, ahead");
            for (final Piece piece : proxy.pieces()) {
                if (piece.name().startsWith("left ")) {
                    final Piece other = named.get("right " + piece.name().substring("left ".length()));
                    assertEquals(-piece.middle().x(), other.middle().x(), 1e-9, piece.name());
                    assertEquals(piece.size(), other.size(), piece.name());
                }
            }
        }
    }

    @Test
    void itsMeshesAreOneToEachSortOfPieceEachInItsDresssColour() {
        final HumanProxy proxy = new HumanProxy(new Usual().man(), dress);
        final List<HumanProxy.Part> parts = proxy.parts();
        assertEquals(Sort.values().length, parts.size());
        for (final HumanProxy.Part part : parts) {
            assertEquals(dress.of(part.sort()), part.tint());
            assertTrue(part.mesh().triangles() > 0);
        }
        assertTrue(parts.stream().mapToInt(part -> part.mesh().triangles()).sum() < 1_000, "a few hundred faces");
    }
}
