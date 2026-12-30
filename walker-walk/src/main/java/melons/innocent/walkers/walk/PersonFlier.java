package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Print;
import com.example.fxsuite.vulkan.flight.Flier;
import com.example.fxsuite.vulkan.flight.SelfDrawn;
import com.example.fxsuite.vulkan.form.Bending;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Pictured;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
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
import java.util.List;
import java.util.Optional;

/**
 * A person made from the seed as a flight's figure: their own skin, bent each picture to how their proxy is held.
 * The proxy is made from the sheet the person was measured into, and is what is walked, seated and laid down; the
 * person only follows it, so whatever a proxy can do a person can. Their bare skin wears a skin's picture; the least
 * that is always covered, briefs and for a woman a band, is the same skin in a plain colour.
 */
public final class PersonFlier implements SelfDrawn {

    private static final double SHEEN = 0.12;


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
        bare = Optional.of(new Looked(card, new Look(pictured, new Surface(new Pictured(0, on.across(),
                new Real(1).less(on.up())).colour(), List.of(), new Colour(SHEEN, SHEEN, SHEEN), 14))));
        worn = Optional.of(card.print(new Layers(skin.width(), skin.height(), List.of(skin.points()))));
        featured = Optional.of(new Featured(card, laid, figure, features));
        final Skinned.Part garment = leafed.part();
        leafy = Optional.of(new Looked(card, new Look(laid, new Shades().of(new Materials.LeafBlade()))));
        leaves = Optional.of(new Shaped(card, new Bending(laid.point(), garment.mesh(), garment.follows())));
        for (final Skinned.Part part : skinned.parts()) {
            sorts.add(part.sort());
            shapes.add(new Shaped(card, new Bending(laid.point(), part.mesh(), part.follows())));
        }
    }

    /** The skin bent to how the proxy is held now: card work, so before a picture and in no pass. */
    @Override
    public void readied(final Flier flier) {
        if (look.isPresent()) {
            // held once here, before the picture: what is drawn then stands as this found it
            held = Optional.of(proxy.held(flier));
            final var pose = skinned.pose(held.get().bones(), flier.headless());
            shapes.forEach(shape -> shape.bent(pose));
            leaves.orElseThrow().bent(pose);
            featured.orElseThrow().bent(pose);
        }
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
        sorts.clear();
        look = Optional.empty();
    }
}
