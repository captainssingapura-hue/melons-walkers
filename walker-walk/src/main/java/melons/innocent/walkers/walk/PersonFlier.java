package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Print;
import com.example.fxsuite.vulkan.flight.Flier;
import com.example.fxsuite.vulkan.flight.SelfDrawn;
import com.example.fxsuite.vulkan.form.Bending;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.render.Bender;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Embossed;
import com.example.fxsuite.vulkan.term.Pictured;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Sunward;
import com.example.fxsuite.vulkan.term.Upon;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import melons.innocent.walkers.body.Figure;
import melons.innocent.walkers.body.Leafed;
import melons.innocent.walkers.body.Skinned;
import melons.innocent.walkers.proxy.Dress;
import melons.innocent.walkers.seed.Seed;
import melons.innocent.walkers.proxy.HumanProxy;
import melons.innocent.walkers.proxy.Sort;
import melons.innocent.walkers.sheet.HumanSheet;
import melons.innocent.walkers.skeleton.Walk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * A person made from the seed as a flight's figure: their own skin, bent each picture to how their proxy is held.
 * The proxy is made from the sheet the person was measured into, and is what is walked, seated and laid down; the
 * person only follows it, so whatever a proxy can do a person can. Their bare skin wears a skin's picture; the least
 * that is always covered, briefs and for a woman a band, is the same skin in a plain colour.
 */
public final class PersonFlier implements SelfDrawn {

    private static final double SHEEN = 0.34;
    /**
     * How much higher the lightest of the skin's picture stands than its darkest, centimetres, unless
     * {@code -Dwalker.skin.fine=} says; and how much of the skin a pixel may cover, centimetres, and still tell.
     */
    private static final String FINE = "0.22";
    private static final double TOLD_APART = 0.12;
    /** The colour light is once it has been through flesh, and how much of it shows at a turn and through. */
    private static final double BLOOD_RED = 1.0;
    private static final double BLOOD_GREEN = 0.3;
    private static final double BLOOD_BLUE = 0.2;
    private static final double TURNS = 1.5;
    private static final double THROUGH = 0.5;


    private final Skinned skinned;
    private final Dress dress;
    private final ProxyFlier proxy;
    private final List<Sort> sorts = new ArrayList<>();
    private final List<Shaped> shapes = new ArrayList<>();
    private final Seed.Pixels skin;
    private Optional<Carried.Held> held = Optional.empty();
    private Optional<Looked> look = Optional.empty();
    private Optional<Looked> bare = Optional.empty();
    private Optional<Print> worn = Optional.empty();
    private Optional<Looked> leafy = Optional.empty();
    private Optional<Shaped> leaves = Optional.empty();
    private final Leafed leafed;
    private final Figure figure;
    private final List<Feature> features;
    private Optional<Featured> featured = Optional.empty();
    private Optional<Bender> bender = Optional.empty();
    /** The green of the leaves worn, and the dark green of what is always covered under them. */
    private final Vec3 leaf = new Vec3(0.3, 0.52, 0.19);
    private final Vec3 under = new Vec3(0.1, 0.2, 0.08);

    /**
     * The person whose body is {@code figure}, measured into {@code sheet}, a woman's where {@code female}, wearing
     * the picture {@code skin} on their bare skin, their proxy in {@code dress}'s colours, walking by {@code walk},
     * with {@code features} fitted: eyes, hair and so on.
     */
    public PersonFlier(final Figure figure, final HumanSheet sheet, final boolean female, final Seed.Pixels skin,
                       final Dress dress, final Walk walk, final List<Feature> features) {
        this.figure = figure;
        this.features = List.copyOf(features);
        this.skinned = new Skinned(figure, sheet, female);
        this.skin = skin;
        this.leafed = new Leafed(figure, female);
        this.dress = dress;
        this.proxy = new ProxyFlier(new HumanProxy(sheet, dress), walk);
    }

    /** How big the engines that move them are to take them, of their full size. */
    public double share() {
        return proxy.share();
    }

    @Override
    public void carded(final Card card, final Laid laid) {
        look = Optional.of(new Looked(card, new Look(laid, new Surface(new Tint().colour(), List.of(),
                new Colour(0, 0, 0), 1))));
        final Laid pictured = laid.picturing(true);
        final Point on = new Seen().at();
        final Colour pictures = new Pictured(0, on.across(), new Real(1).less(on.up())).colour();
        final double fine = Double.parseDouble(System.getProperty("walker.skin.fine", FINE));
        // how squarely the sun falls on a point, and how squarely it falls on its back
        final Real falls = new Upon().out().dot(new Sunward().way());
        final Real lit = falls.most(new Real(0));
        // light goes a little way into skin and comes out red: most seen where light turns to shade
        final Real turning = lit.raised(2).times(new Real(1).less(lit).raised(2)).times(TURNS);
        final Colour soft = pictures.lit(new Colour(1, 1, 1).plus(new Colour(BLOOD_RED, BLOOD_GREEN, BLOOD_BLUE)
                .scaled(turning)));
        // and comes through what is thin, as an ear is, where the sun is behind it
        final Colour through = pictures.lit(new Colour(BLOOD_RED, BLOOD_GREEN, BLOOD_BLUE)).lit(new Sunward().light())
                .scaled(on.along().times(falls.times(-1).most(new Real(0))).times(THROUGH));
        bare = Optional.of(new Looked(card, new Look(pictured, new Surface(soft, List.of(),
                new Colour(SHEEN, SHEEN, SHEEN), 30).glowing(through, 1).asLight()
                // light spreads under skin: said beside its colour, for whoever makes the picture to spread
                .scattering(1)
                // and its fine surface is only said: where its picture is darker, as in a pore or a crease, it
                // lies lower, as far as a pixel is fine enough to tell
                .facing(new Embossed(pictures.evened().times(fine).times(new Real(1).less(new Seen().covers()
                        .over(TOLD_APART)).held(0, 1))).facing())
                // skin is a little oily: seen at a glance it mirrors the sky faintly, which rims a cheek and a shoulder
                .mirroring(new Colour(0.01, 0.01, 0.01)).glancing(new Colour(0.2, 0.2, 0.22)))));
        worn = Optional.of(card.print(new Layers(skin.width(), skin.height(), List.of(skin.points()))));
        // bent by the card itself, all of a person's forms in one go, unless -Dwalker.bent=java says in Java
        bender = "java".equals(System.getProperty("walker.bent", "card")) ? Optional.empty()
                : Optional.of(new Bender(card, laid.point()));
        featured = Optional.of(new Featured(card, laid, figure, features, bender));
        final Skinned.Part garment = leafed.part();
        leafy = Optional.of(new Looked(card, new Look(laid, new Shades().of(new Materials.LeafBlade()))));
        leaves = Optional.of(bound(card, new Bending(laid.point(), garment.mesh(), garment.follows())));
        for (final Skinned.Part part : skinned.parts()) {
            sorts.add(part.sort());
            shapes.add(bound(card, new Bending(laid.point(), part.mesh(), part.follows())));
        }
    }

    /** The skin bent to how the proxy is held now: card work, so before a picture and in no pass. */
    @Override
    public void readied(final Flier flier) {
        if (look.isPresent()) {
            // held once here, before the picture: what is drawn then stands as this found it
            held = Optional.of(proxy.held(flier));
            final var pose = skinned.pose(held.get().bones(), flier.headless());
            final List<Shaped> all = new ArrayList<>(shapes);
            all.add(leaves.orElseThrow());
            all.addAll(featured.orElseThrow().forms());
            if (bender.isPresent()) {
                bender.get().bent(all, Collections.nCopies(all.size(), pose));
            } else {
                all.forEach(shape -> shape.bent(pose));
            }
        }
    }

    /** {@code bending} on the card, to be bent by the card where it is to be, else in Java. */
    private Shaped bound(final Card card, final Bending bending) {
        return bender.map(by -> new Shaped(card, bending, by)).orElseGet(() -> new Shaped(card, bending));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera, final Flier flier) {
        if (held.isEmpty()) {
            return;
        }
        final Mat4 stands = held.get().stands();
        leafy.ifPresent(green -> green.drawn(pass, leaves.orElseThrow(), stands, camera, 1, leaf));
        featured.ifPresent(all -> all.drawn(pass, camera, stands));
        for (int part = 0; look.isPresent() && part < shapes.size(); part++) {
            if (sorts.get(part) == Sort.SKIN) {
                bare.orElseThrow().drawn(pass, shapes.get(part), stands, camera, 1, new Vec3(1, 1, 1),
                        worn.orElseThrow().place());
            } else {
                look.get().drawn(pass, shapes.get(part), stands, camera, 1, under);
            }
        }
    }

    @Override
    public Vec3 eyes(final Flier flier) {
        return proxy.eyes(flier);
    }

    @Override
    public double head() {
        return proxy.head();
    }

    @Override
    public void uncarded() {
        look.ifPresent(Looked::close);
        bare.ifPresent(Looked::close);
        leafy.ifPresent(Looked::close);
        featured.ifPresent(Featured::close);
        featured = Optional.empty();
        leaves.ifPresent(Shaped::close);
        leafy = Optional.empty();
        leaves = Optional.empty();
        worn.ifPresent(Print::close);
        bare = Optional.empty();
        worn = Optional.empty();
        shapes.forEach(Shaped::close);
        shapes.clear();
        bender.ifPresent(Bender::close);
        bender = Optional.empty();
        shapes.clear();
        sorts.clear();
        look = Optional.empty();
    }
}
