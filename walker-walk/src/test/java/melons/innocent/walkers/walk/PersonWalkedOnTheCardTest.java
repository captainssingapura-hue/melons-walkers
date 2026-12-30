package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flier;
import com.example.fxsuite.vulkan.flight.Grounding;
import com.example.fxsuite.vulkan.flight.Reposed;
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
import melons.innocent.walkers.body.Made;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * People made from the seed as a flight's figure, on the card: in a row, the man walking and the woman running, each
 * mid stride, one in the air, one on jets, one seated and one lying, their skin bent to how their proxies are held
 * and drawn by the figure itself as a walk would have it drawn, with their shadows by rays, which see the bent skin.
 * The validation layer has nothing to say; the picture is kept in {@code target/card}.
 */
class PersonWalkedOnTheCardTest {

    private static final int WIDTH = 1280;
    private static final int HEIGHT = 480;

    private final Daylight day = new Daylight();
    private final Made made = new Made();
    private final List<Double> strides = new ArrayList<>();

    /** What grounds a figure, said outright. */
    private static final class Said implements Grounding {

        private final boolean afoot;
        private final Optional<Reposed> reposed;
        private double strode;

        Said(final boolean afoot, final Optional<Reposed> reposed) {
            this.afoot = afoot;
            this.reposed = reposed;
        }

        @Override
        public Optional<Aloft> walked(final Aloft before, final Step told, final double seconds) {
            return Optional.empty();
        }

        @Override
        public boolean afoot() {
            return afoot;
        }

        @Override
        public double rise(final double across, final double along) {
            return 0;
        }

        @Override
        public double strode() {
            return strode;
        }

        @Override
        public Optional<Reposed> reposed() {
            return reposed;
        }
    }

    @Test
    void walkingRunningAloftSeatedAndLyingItDrawsItselfAndTheValidationLayerSaysNothing() throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        final List<PersonFlier> fliers = new ArrayList<>();
        final List<Flier> told = new ArrayList<>();
        add(fliers, told, "woman", -900, new Said(true, Optional.empty()), new Vec3(0, 0, 0), 0, 0);
        add(fliers, told, "man", -750, new Said(true, Optional.empty()), new Vec3(0, 0, 0), 0, 0);
        add(fliers, told, "man", -500, new Said(true, Optional.empty()), new Vec3(0, 0, 150), 0, 42);
        add(fliers, told, "woman", -300, new Said(true, Optional.empty()), new Vec3(0, 0, 640), 0, 52);
        add(fliers, told, "man", -100, new Said(false, Optional.empty()), new Vec3(0, 200, 100), 0, 0);
        add(fliers, told, "woman", 100, new Said(false, Optional.empty()), new Vec3(0, 0, 1200), 1, 0);
        add(fliers, told, "man", 300, new Said(false, Optional.of(new Reposed(false, new Mat4(new Vec3(300, 45,
                0)), 30))), new Vec3(0, 0, 0), 0, 0);
        add(fliers, told, "woman", 500, new Said(false, Optional.of(new Reposed(true, new Mat4(new Vec3(500, 30,
                0)), 0))), new Vec3(0, 0, 0), 0, 0);
        final Map<String, Camera> shots = new LinkedHashMap<>();
        shots.put("people-walked", new Orbit(new Vec3(0, 80, 0), 115, 10, 1250).camera(22, 10));
        shots.put("people-close", new Orbit(new Vec3(-400, 95, 60), 150, 4, 520).camera(26, 10));
        shots.put("people-standing", new Orbit(new Vec3(-825, 90, 0), 165, 4, 520).camera(22, 10));
        shots.put("people-standing-behind", new Orbit(new Vec3(-825, 90, 0), -20, 8, 520).camera(22, 10));
        shots.put("people-faces", new Orbit(new Vec3(-400, 150, 60), 160, 2, 330).camera(16, 10));
        final Vec3 grey = new Vec3(0.69, 0.69, 0.69);
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Shaded shadows = new Shaded(card, laid, 2048);
                 Looked plain = new Looked(card, new Look(laid, new Surface(new Tint().colour(), List.of(),
                         new Colour(0, 0, 0), 1)));
                 Shaped box = new Shaped(card, laid, new Cuboid(1, 1, 1).formed())) {
                fliers.forEach(flier -> flier.carded(card, laid));
                for (int which = 0; which < fliers.size(); which++) {
                    fliers.get(which).readied(told.get(which));
                    ((Said) told.get(which).ground()).strode = strides.get(which) * fliers.get(which).share();
                    fliers.get(which).readied(told.get(which));
                }
                for (final Map.Entry<String, Camera> shot : shots.entrySet()) {
                final Camera camera = shot.getValue();
                final Consumer<Pass> standing = pass -> {
                    for (int which = 0; which < fliers.size(); which++) {
                        fliers.get(which).drawn(pass, camera, told.get(which));
                    }
                    plain.drawn(pass, box, new Mat4(new Vec3(300, 22.5, -20)).times(new Sized(50, 45, 60)
                            .matrix()), camera, 1, new Vec3(0.45, 0.3, 0.2));
                    plain.drawn(pass, box, new Mat4(new Vec3(500, 15, 0)).times(new Sized(90, 30, 200).matrix()),
                            camera, 1, new Vec3(0.45, 0.3, 0.2));
                };
                final Consumer<Pass> all = pass -> {
                    plain.drawn(pass, box, new Mat4(new Vec3(0, -50, 0)).times(new Sized(6000, 100, 6000)
                            .matrix()), camera, 1, grey);
                    standing.accept(pass);
                };
                shadows.drawn(canvas, day.sky(), new Framed(laid, camera, day.light()), Shadowing.RAYS,
                        new Beam(new Vec3(0, 0, 0), day.light().sunTowards(), 1600, 1600), standing, all);
                ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png",
                        folder.resolve(shot.getKey() + ".png").toFile());
                }
                fliers.forEach(PersonFlier::uncarded);
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private void add(final List<PersonFlier> fliers, final List<Flier> told, final String who, final double across,
                     final Said ground, final Vec3 going, final double thrust, final double strode) {
        final PersonFlier flier = new People(who).person(made);
        final Aloft shown = new Aloft(new Vec3(across, ground.afoot() ? 0 : 60, 0), 0, going, 3, thrust);
        final Flier first = new Flier(shown, ground, flier.share(), false);
        strides.add(strode);
        fliers.add(flier);
        told.add(first);
    }
}
