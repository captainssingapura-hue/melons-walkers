package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flier;
import com.example.fxsuite.vulkan.flight.SelfDrawn;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Drum;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.walkers.proxy.Bone;
import melons.innocent.walkers.proxy.HumanProxy;
import melons.innocent.walkers.proxy.Piece;
import melons.innocent.walkers.skeleton.Walk;

import java.util.List;
import java.util.Optional;

/**
 * A person's proxy as a flight's figure, drawing itself as the walks' bots do, held by the engine's own skeleton:
 * walking by its walk, in the air, on jets, seated and lying where it rests. Each piece follows one bone.
 */
public final class ProxyFlier implements SelfDrawn {

    private static final int SIDES = 10;
    private static final double SOFT = 0.12;

    private final HumanProxy proxy;
    private final List<Piece> pieces;
    private final Carried carried;
    private Optional<Looked> look = Optional.empty();
    private Optional<Shaped> box = Optional.empty();
    private Optional<Shaped> drum = Optional.empty();

    /** {@code proxy}, walked by the skeleton's own walk. */
    public ProxyFlier(final HumanProxy proxy) {
        this(proxy, Walk.NATURAL);
    }

    /** {@code proxy}, walked by {@code walk}. */
    public ProxyFlier(final HumanProxy proxy, final Walk walk) {
        this.proxy = proxy;
        this.pieces = proxy.pieces();
        this.carried = new Carried(proxy.sheet(), walk);
    }

    /** How big the engines that move it are to take it, of their full size: as tall as its sheet says. */
    public double share() {
        return carried.share();
    }

    @Override
    public void carded(final Card card, final Laid laid) {
        look = Optional.of(new Looked(card, new Look(laid, new Surface(new Tint().colour(), List.of(),
                new Colour(0, 0, 0), 1))));
        box = Optional.of(new Shaped(card, laid, new Cuboid(1, 1, 1).formed()));
        drum = Optional.of(new Shaped(card, laid, new Drum(SIDES, SOFT).formed()));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera, final Flier flier) {
        if (look.isEmpty()) {
            return;
        }
        final Carried.Held held = held(flier);
        for (final Piece piece : pieces) {
            if (flier.headless() && (piece.bone() == Bone.HEAD || piece.bone() == Bone.NECK)) {
                continue;
            }
            look.get().drawn(pass, (piece.round() ? drum : box).orElseThrow(),
                    held.stands().times(held.bones().get(piece.bone())).times(piece.stands()), camera, 1,
                    proxy.dress().of(piece.sort()));
        }
    }

    /** Where it stands and how each of its bones is moved, as {@code flier} has it. */
    Carried.Held held(final Flier flier) {
        return carried.held(flier);
    }

    /** {@code at}, in the figure's own frame, in the world where {@code shown} has the figure. */
    private Vec3 placed(final Aloft shown, final Vec3 at) {
        final double sin = Math.sin(Math.toRadians(shown.yaw()));
        final double cos = Math.cos(Math.toRadians(shown.yaw()));
        return new Vec3(shown.feet().x() + cos * at.x() + sin * at.z(), shown.feet().y() + at.y(),
                shown.feet().z() - sin * at.x() + cos * at.z());
    }

    @Override
    public Vec3 eyes(final Flier flier) {
        return placed(flier.shown(), proxy.eyes().times(carried.scale(flier)));
    }

    @Override
    public double head() {
        return proxy.eyes().y() / carried.share();
    }

    @Override
    public void uncarded() {
        look.ifPresent(Looked::close);
        box.ifPresent(Shaped::close);
        drum.ifPresent(Shaped::close);
        look = Optional.empty();
        box = Optional.empty();
        drum = Optional.empty();
    }
}
