package melons.innocent.walkers.proxy;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.walkers.sheet.Usual;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The usual woman's and man's proxies on the card, standing side by side on grey ground in the bench's day, drawn by
 * the engine's renderer with their shadows. Each is in its own colours where its sheet has its chest; the validation
 * layer has nothing to say. The pictures are kept in {@code target/card}.
 */
class ProxiesOnTheCardTest {

    private static final int WIDTH = 640;
    private static final int HEIGHT = 480;
    private static final int PIXELS = 1024;

    private final Daylight day = new Daylight();
    private final Surface told = new Surface(new Tint().colour(), List.of(), new Colour(0, 0, 0), 1);
    private final Vec3 grey = new Vec3(0.69, 0.69, 0.69);
    private final HumanProxy woman = new HumanProxy(new Usual().woman(),
            new Dress(new Vec3(0.86, 0.66, 0.54), new Vec3(0.16, 0.1, 0.07), new Vec3(0.72, 0.16, 0.2),
                    new Vec3(0.2, 0.2, 0.24), new Vec3(0.12, 0.1, 0.1)));
    private final HumanProxy man = new HumanProxy(new Usual().man(),
            new Dress(new Vec3(0.62, 0.44, 0.33), new Vec3(0.07, 0.06, 0.05)));
    private final Mat4 hers = new Mat4(new Vec3(-45, 0, 0));
    private final Mat4 his = new Mat4(new Vec3(45, 0, 0));

    @Test
    void bothStandInTheirOwnColoursWithTheirShadowsAndTheValidationLayerSaysNothing() throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        final Camera front = new Orbit(new Vec3(0, 90, 0), 180, 8, 520).camera(48, 10);
        final Camera side = new Orbit(new Vec3(0, 90, 0), 135, 14, 520).camera(48, 10);
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Shaded shadows = new Shaded(card, laid, PIXELS);
                 Looked look = new Looked(card, new Look(laid, told));
                 Shaped box = new Shaped(card, laid, new Cuboid(1, 1, 1).formed())) {
                final List<Runnable> closing = new ArrayList<>();
                final List<Consumer<Pass>> figures = new ArrayList<>();
                for (final Camera camera : List.of(front, side)) {
                    figures.clear();
                    figures.add(figure(card, laid, look, woman, hers, camera, closing));
                    figures.add(figure(card, laid, look, man, his, camera, closing));
                    final List<Consumer<Pass>> now = List.copyOf(figures);
                    final Consumer<Pass> standing = pass -> now.forEach(one -> one.accept(pass));
                    final Consumer<Pass> all = pass -> {
                        look.drawn(pass, box, new Mat4(new Vec3(0, -50, 0))
                                .times(new Sized(4000, 100, 4000).matrix()), camera, 1, grey);
                        standing.accept(pass);
                    };
                    final Beam beam = new Beam(new Vec3(0, 0, 0), day.light().sunTowards(), 900, 900);
                    shadows.drawn(canvas, day.sky(), new Framed(laid, camera, day.light()), Shadowing.RAYS, beam,
                            standing, all);
                    final Picture seen = new Picture(canvas.width(), canvas.pixels());
                    ImageIO.write(seen.image(), "png", folder.resolve(camera == front ? "proxies-front.png"
                            : "proxies-side.png").toFile());
                    if (camera == front) {
                        assertTrue(reddish(seen, front, new Vec3(-45, 118, 12)), "her top is red");
                        assertTrue(!reddish(seen, front, new Vec3(45, 128, 13)), "his is not");
                    }
                }
                closing.forEach(Runnable::run);
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** What draws {@code proxy} standing where {@code stands} puts it, its meshes on the card until closed. */
    private Consumer<Pass> figure(final Card card, final Laid laid, final Looked look, final HumanProxy proxy,
                                  final Mat4 stands, final Camera camera, final List<Runnable> closing) {
        final List<Consumer<Pass>> draws = new ArrayList<>();
        for (final HumanProxy.Part part : proxy.parts()) {
            final Shaped shaped = new Shaped(card, laid, part.mesh());
            closing.add(shaped::close);
            draws.add(pass -> look.drawn(pass, shaped, stands, camera, 1, part.tint()));
        }
        return pass -> draws.forEach(draw -> draw.accept(pass));
    }

    private boolean reddish(final Picture picture, final Camera camera, final Vec3 point) {
        final Vec3 shown = camera.seen((double) WIDTH / HEIGHT).clip(camera.from(point)).shown();
        final int x = (int) ((shown.x() + 1) / 2 * WIDTH);
        final int y = (int) ((shown.y() + 1) / 2 * HEIGHT);
        return picture.part(x, y, 0) > 2 * picture.part(x, y, 2) + 20;
    }
}
