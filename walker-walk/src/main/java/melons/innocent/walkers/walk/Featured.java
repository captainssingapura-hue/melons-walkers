package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Print;
import com.example.fxsuite.vulkan.form.Bending;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.render.Bender;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Pictured;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.walkers.body.Figure;
import melons.innocent.walkers.body.Fitted;
import melons.innocent.walkers.body.Skinned;
import melons.innocent.walkers.proxy.Sort;
import melons.innocent.walkers.seed.Seed;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A person's eyes, brows, lashes and hair on the card: each fitted to their body, bending with it, and wearing its
 * own picture; hair, brows and lashes there only where their pictures are.
 */
final class Featured implements AutoCloseable {

    private static final double SHINE = 0.35;
    private static final double DULL = 0.08;
    /** How much a told head of hair shines. */
    private static final double SHEEN = 0.22;
    /** How bright an eye's highlight is; how high in the eye the lid's shade begins, and how much it takes. */
    private static final double WET = 0.9;
    private static final double LID = 0.62;
    private static final double SHADED = 0.35;

    private final Looked whole;
    private final Looked cut;
    private final Looked toned;
    private final Looked wet;
    private final List<Feature> features;
    private final List<Shaped> shapes = new ArrayList<>();
    private final List<Print> prints = new ArrayList<>();
    private final List<Copies> once = new ArrayList<>();
    private final List<Shaped> caps = new ArrayList<>();

    /** {@code features}, fitted to {@code figure}, on {@code card}. */
    Featured(final Card card, final Laid laid, final Figure figure, final List<Feature> features,
             final Optional<Bender> bender) {
        this.features = List.copyOf(features);
        final Laid pictured = laid.picturing(true);
        final Point on = new Seen().at();
        final Pictured worn = new Pictured(0, on.across(), new Real(1).less(on.up()));
        this.whole = new Looked(card, new Look(pictured, new Surface(worn.colour(), List.of(), new Colour(SHINE,
                SHINE, SHINE), 60)));
        this.cut = new Looked(card, new Look(pictured, new Surface(worn.colour(), List.of(), new Colour(DULL, DULL,
                DULL), 12).onlyWhere(worn.solid())));
        // a head of hair told its colour: its picture, evened, says only how light each strand is
        this.toned = new Looked(card, new Look(pictured, new Surface(new Tint().colour().scaled(worn.colour()
                .evened()), List.of(), new Colour(SHEEN, SHEEN, SHEEN), 26)
                .glowing(new StrandShine().shine(worn.colour().evened()), 1).asLight().onlyWhere(worn.solid())));
        // an eye is wet: a sharp highlight, the sky in it at a glance, and the lid's shade over its top
        final Real lidded = new Real(1).less(on.along().less(new Real(LID)).over(1 - LID).held(0, 1).times(SHADED));
        this.wet = new Looked(card, new Look(pictured, new Surface(worn.colour().scaled(lidded), List.of(),
                new Colour(WET, WET, WET), 320).mirroring(new Colour(0.07, 0.07, 0.08))
                .glancing(new Colour(0.5, 0.5, 0.55)).onlyWhere(worn.solid())));
        final Seed seed = new Seed();
        for (final Feature feature : features) {
            final Skinned.Part part = new Fitted(figure, seed, feature.folder()).part(Sort.HAIR, feature.cut());
            shapes.add(bound(card, new Bending(laid.point(), part.mesh(), part.follows()), bender));
            final Seed.Pixels painted = seed.picture(feature.picture());
            final Seed.Pixels picture = feature.told().isPresent() ? new Strands(painted).evened() : painted;
            if (feature.casts()) {
                final Skinned.Part cap = new Capped(part, painted).part();
                caps.add(bound(card, new Bending(laid.point(), cap.mesh(), cap.follows()), bender));
            }
            final Print print = card.print(new Layers(picture.width(), picture.height(), List.of(picture.points())));
            prints.add(print);
            // what is cut out of a picture is solid all over to a ray: a lash would put the eye under it in the
            // dark. So it is drawn as the one copy of itself that stands for no ray
            once.add(card.copies(pictured, 1).standing(!feature.cut()).filled(List.of(pictured.copied(new Mat4(),
                    print.place()))));
        }
    }

    /** {@code bending} on the card, to be bent by {@code bender} where there is one, else in Java. */
    private Shaped bound(final Card card, final Bending bending, final Optional<Bender> bender) {
        return bender.map(by -> new Shaped(card, bending, by)).orElseGet(() -> new Shaped(card, bending));
    }

    /** Every form of theirs that bends with the body: what is drawn, and what only casts. */
    List<Shaped> forms() {
        final List<Shaped> all = new ArrayList<>(shapes);
        all.addAll(caps);
        return all;
    }

    /** All of them drawn, the person standing as {@code stands} says. */
    void drawn(final Pass pass, final Camera camera, final Mat4 stands) {
        if (pass.gathers()) {
            // what casts for the hair stands for rays and is in no picture
            caps.forEach(cap -> whole.drawn(pass, cap, stands, camera, 1, new Vec3(1, 1, 1)));
        }
        for (int one = 0; one < shapes.size(); one++) {
            final Feature feature = features.get(one);
            final Looked with = feature.wet() ? wet : feature.told().isPresent() ? toned : feature.cut() ? cut : whole;
            with.drawn(pass, shapes.get(one), stands, camera, 1, feature.told().orElse(new Vec3(1, 1, 1)),
                    once.get(one));
        }
    }

    @Override
    public void close() {
        once.forEach(Copies::close);
        shapes.forEach(Shaped::close);
        caps.forEach(Shaped::close);
        prints.forEach(Print::close);
        wet.close();
        toned.close();
        whole.close();
        cut.close();
    }
}
