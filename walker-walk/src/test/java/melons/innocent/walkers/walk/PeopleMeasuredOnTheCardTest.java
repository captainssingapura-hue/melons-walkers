package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flier;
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
import com.example.fxsuite.vulkan.worked.Truly;
import melons.innocent.walkers.body.Made;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * What the eight people cost, measured on the card at the window's size and told, never held to: bending them in
 * Java against on the card; and a frame of them with the light on their skin spread or not, a face filling the
 * picture and all eight small. Run only with {@code -Dbench.measure=true}, with nothing else on the card.
 */
class PeopleMeasuredOnTheCardTest {

    private static final int WIDTH = 3840;
    private static final int HEIGHT = 2080;
    private static final int WARMED = 8;
    private static final int TIMED = 40;

    @Test
    void whatBendingThemAndSpreadingTheirSkinsLightCost() {
        Assumptions.assumeTrue(Boolean.getBoolean("bench.measure"), "asked for by -Dbench.measure=true");
        final Daylight day = new Truly().set(55, 232, false);
        final Vec3 grey = new Vec3(0.69, 0.69, 0.69);
        for (final String bent : List.of("java", "card")) {
            System.setProperty("walker.bent", bent);
            final List<PersonFlier> fliers = new ArrayList<>();
            final List<Flier> told = new ArrayList<>();
            final List<Cast> cast = new Variations().all();
            final Made made = new Made();
            for (int one = 0; one < cast.size(); one++) {
                fliers.add(cast.get(one).person(made));
                told.add(new Flier(new Aloft(new Vec3((one - (cast.size() - 1) / 2.0) * 90, 0, 0), 0,
                        new Vec3(0, 0, 0), 3, 0), new PortraitsOnTheCardTest.Said(true, Optional.empty()),
                        fliers.get(one).share(), false));
            }
            try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
                final Laid laid = new Laid().asking(card.rays());
                try (Shaded shadows = new Shaded(card, laid, 2048); Developing developing = new Developing(card);
                     Looked plain = new Looked(card, new Look(laid, new Surface(new Tint().colour(), List.of(),
                             new Colour(0, 0, 0), 1)));
                     Shaped box = new Shaped(card, laid, new Cuboid(1, 1, 1).formed())) {
                    fliers.forEach(flier -> flier.carded(card, laid));
                    final Runnable posed = () -> {
                        for (int which = 0; which < fliers.size(); which++) {
                            fliers.get(which).readied(told.get(which));
                        }
                    };
                    System.out.println("bent in " + bent + ": " + timed(posed) + " ms for all eight");
                    for (final String view : List.of("a face filling the picture", "all eight small")) {
                        final Camera camera = view.startsWith("a face")
                                ? new Orbit(new Vec3(225, 163, 6), 160, 0, 48).camera(22, 5)
                                : new Orbit(new Vec3(0, 92, 0), 180, 2, 900).camera(26, 10);
                        for (final boolean spread : List.of(false, true)) {
                            final Consumer<Pass> standing = pass -> {
                                for (int which = 0; which < fliers.size(); which++) {
                                    fliers.get(which).drawn(pass, camera, told.get(which));
                                }
                            };
                            final Consumer<Pass> all = pass -> {
                                plain.drawn(pass, box, new Mat4(new Vec3(0, -50, 0)).times(new Sized(6000, 100, 6000)
                                        .matrix()), camera, 1, grey);
                                standing.accept(pass);
                                pass.laidOver();
                            };
                            final double frame = timed(() -> {
                                developing.told(canvas, new Asked.Brightness(true, true, 0, 0), day.light());
                                if (spread) {
                                    developing.spreading(camera, HEIGHT);
                                } else {
                                    developing.unspread();
                                }
                                shadows.drawn(canvas, day.sky(), new Framed(laid, camera, day.light())
                                        .brightened(true), Shadowing.RAYS, new Beam(new Vec3(0, 0, 0),
                                        day.light().sunTowards(), 1600, 1600), standing, all);
                            });
                            System.out.println("bent in " + bent + ", " + view + ", light " + (spread ? "spread"
                                    : "as it falls") + ": " + frame + " ms a frame");
                        }
                    }
                    developing.told(canvas, new Asked.Brightness(), day.light());
                    fliers.forEach(PersonFlier::uncarded);
                }
            }
        }
        System.clearProperty("walker.bent");
    }

    /** How long {@code done} takes, milliseconds, the middle one of many once it is warm, to a hundredth. */
    private double timed(final Runnable done) {
        for (int time = 0; time < WARMED; time++) {
            done.run();
        }
        final List<Long> took = new ArrayList<>();
        for (int time = 0; time < TIMED; time++) {
            final long began = System.nanoTime();
            done.run();
            took.add(System.nanoTime() - began);
        }
        took.sort(null);
        return Math.round(took.get(TIMED / 2) / 1e4) / 100.0;
    }
}
