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
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Pictured;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.walkers.body.Figure;
import melons.innocent.walkers.body.Skinned;
import melons.innocent.walkers.proxy.Dress;
import melons.innocent.walkers.seed.Seed;
import melons.innocent.walkers.proxy.HumanProxy;
import melons.innocent.walkers.proxy.Sort;
import melons.innocent.walkers.sheet.HumanSheet;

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
    private Optional<Looked> look = Optional.empty();
    private Optional<Looked> bare = Optional.empty();
    private Optional<Print> worn = Optional.empty();

    /**
     * The person whose body is {@code figure}, measured into {@code sheet}, a woman's where {@code female}, wearing
     * the picture {@code skin} on their bare skin and {@code dress}'s colours on what is always covered.
     */
    public PersonFlier(final Figure figure, final HumanSheet sheet, final boolean female, final Seed.Pixels skin,
                       final Dress dress) {
        this.skinned = new Skinned(figure, sheet, female);
        this.skin = skin;
        this.dress = dress;
        this.proxy = new ProxyFlier(new HumanProxy(sheet, dress));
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
        for (final Skinned.Part part : skinned.parts()) {
            sorts.add(part.sort());
            shapes.add(new Shaped(card, new Bending(laid.point(), part.mesh(), part.follows())));
        }
    }

    /** The skin bent to how the proxy is held now: card work, so before a picture and in no pass. */
    @Override
    public void readied(final Flier flier) {
        if (look.isPresent()) {
            final var pose = skinned.pose(proxy.bones(flier), flier.headless());
            shapes.forEach(shape -> shape.bent(pose));
        }
    }

    @Override
    public void drawn(final Pass pass, final Camera camera, final Flier flier) {
        for (int part = 0; look.isPresent() && part < shapes.size(); part++) {
            if (sorts.get(part) == Sort.SKIN) {
                bare.orElseThrow().drawn(pass, shapes.get(part), proxy.stands(flier), camera, 1, new Vec3(1, 1, 1),
                        worn.orElseThrow().place());
            } else {
                look.get().drawn(pass, shapes.get(part), proxy.stands(flier), camera, 1, dress.of(sorts.get(part)));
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
        worn.ifPresent(Print::close);
        bare = Optional.empty();
        worn = Optional.empty();
        shapes.forEach(Shaped::close);
        shapes.clear();
        sorts.clear();
        look = Optional.empty();
    }
}
