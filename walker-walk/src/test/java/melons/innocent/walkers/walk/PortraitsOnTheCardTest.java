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
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Truly;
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
 * The people there are to try, standing still on the card, to be judged for how they look: all of them in a row
 * from before and from behind, and their faces close to, two at a time. The validation layer has nothing to say;
 * the pictures are kept in {@code target/card}.
 */
class PortraitsOnTheCardTest {

    /** A face truly lit, seen from so far round and down, with its light spread or not. */
    private record Bright(String name, double round, double down, boolean spread) {
    }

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
    void eachOfThemStandsToBeLookedAtAndTheValidationLayerSaysNothing() throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        final List<PersonFlier> fliers = new ArrayList<>();
        final List<Flier> told = new ArrayList<>();
        final List<Cast> cast = new Variations().all();
        for (int one = 0; one < cast.size(); one++) {
            final PersonFlier flier = cast.get(one).person(made);
            fliers.add(flier);
            strides.add(0.0);
            told.add(new Flier(new Aloft(new Vec3((one - (cast.size() - 1) / 2.0) * 90, 0, 0), 0,
                    new Vec3(0, 0, 0), 3, 0), new Said(true, Optional.empty()), flier.share(), false));
        }
        final Map<String, Camera> shots = new LinkedHashMap<>();
        shots.put("portraits-front", new Orbit(new Vec3(0, 92, 0), 180, 2, 900).camera(26, 10));
        shots.put("portraits-behind", new Orbit(new Vec3(0, 92, 0), 0, 4, 900).camera(26, 10));
        for (int pair = 0; pair < 4; pair++) {
            shots.put("portraits-faces-" + (pair + 1), new Orbit(new Vec3(270 - pair * 180, 152, 0), 172, 0, 210)
                    .camera(24, 10));
        }
        shots.put("portraits-close-woman", new Orbit(new Vec3(225, 152, 6), 165, 0, 75).camera(22, 5));
        shots.put("portraits-close-man", new Orbit(new Vec3(315, 164, 6), 195, 0, 75).camera(22, 5));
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
                // and truly lit, a face close to, as it is and with its light spread under the skin
                final Daylight truly = new Truly().set(day.light().sunHigh(), day.light().sunRound(), false);
                try (Developing developing = new Developing(card)) {
                    // as it is and spread, from a little to one side; and from two ways the sun may glint off it
                    for (final Bright bright : List.of(new Bright("plain", 160, 0, false), new Bright("spread", 160,
                            0, true), new Bright("glint", 215, -14, true), new Bright("glint-2", 120, -14, true))) {
                        final boolean spread = bright.spread();
                        final Camera close = new Orbit(new Vec3(225, 163, 6), bright.round(), bright.down(), 48)
                                .camera(22, 5);
                        developing.told(canvas, new Asked.Brightness(true, true, 0, 0), truly.light());
                        if (spread) {
                            developing.spreading(close, canvas.height());
                        } else {
                            developing.unspread();
                        }
                        final Consumer<Pass> standing = pass -> {
                            for (int which = 0; which < fliers.size(); which++) {
                                fliers.get(which).drawn(pass, close, told.get(which));
                            }
                        };
                        shadows.drawn(canvas, truly.sky(), new Framed(laid, close, truly.light()).brightened(true),
                                Shadowing.RAYS, new Beam(new Vec3(0, 0, 0), truly.light().sunTowards(), 1600, 1600),
                                standing, standing.andThen(Pass::laidOver));
                        ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png",
                                folder.resolve("portraits-bright-" + bright.name() + ".png").toFile());
                    }
                    developing.told(canvas, new Asked.Brightness(), truly.light());
                }
                fliers.forEach(PersonFlier::uncarded);
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
