package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flier;
import com.example.fxsuite.vulkan.flight.Reposed;
import com.example.fxsuite.vulkan.flight.SelfDrawn;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Drum;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.walkers.proxy.Bone;
import melons.innocent.walkers.proxy.Gait;
import melons.innocent.walkers.proxy.Held;
import melons.innocent.walkers.proxy.HumanProxy;
import melons.innocent.walkers.proxy.Jointed;
import melons.innocent.walkers.proxy.Piece;
import melons.innocent.walkers.proxy.Posed;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A person's proxy as a flight's figure, drawing itself as the walks' bots do: on its feet by the simple gait, its
 * stride carried on by how far it has walked and its lower foot on its own ground; in the air; on jets, pitched the
 * way it goes; seated and lying where it rests. Its feet are not planted, and it has no jets to be drawn.
 *
 * <p>How far through its stride it is, it keeps, as the walks' other figures do; nothing else from one picture to
 * the next.
 */
public final class ProxyFlier implements SelfDrawn {

    /** How tall the figure is that a flight's size is a share of. */
    private static final double FULL = 188;
    private static final double TURNS_HEAD = 80;
    private static final int SIDES = 10;
    private static final double SOFT = 0.12;

    private final HumanProxy proxy;
    private final List<Piece> pieces;
    private final Gait gait;
    private final Jointed joints;
    private Optional<Looked> look = Optional.empty();
    private Optional<Shaped> box = Optional.empty();
    private Optional<Shaped> drum = Optional.empty();
    private double stride;
    private double walked = Double.NaN;

    /** {@code proxy}, walked. */
    public ProxyFlier(final HumanProxy proxy) {
        this.proxy = proxy;
        this.pieces = proxy.pieces();
        this.gait = new Gait(proxy.sheet());
        this.joints = new Jointed(proxy.sheet());
    }

    /** How big the engines that move it are to take it, of their full size: as tall as its sheet says. */
    public double share() {
        return proxy.sheet().tall() / FULL;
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
        final Mat4 stands = stands(flier);
        final Map<Bone, Mat4> bones = bones(flier);
        for (final Piece piece : pieces) {
            if (flier.headless() && piece.bone() == Bone.HEAD) {
                continue;
            }
            look.get().drawn(pass, (piece.round() ? drum : box).orElseThrow(),
                    stands.times(bones.get(piece.bone())).times(piece.stands()), camera, 1,
                    proxy.dress().of(piece.sort()));
        }
    }

    /** What takes the figure's own frame, at its own size, to the world as {@code flier} has it. */
    Mat4 stands(final Flier flier) {
        final Mat4 sized = new Sized(scale(flier)).matrix();
        final Optional<Reposed> reposed = flier.ground().reposed();
        if (reposed.isPresent()) {
            return reposed.get().at().times(sized);
        }
        final Aloft shown = flier.shown();
        return new Mat4(shown.feet()).times(new Turned(new Vec3(0, 1, 0), shown.yaw()).matrix()).times(sized);
    }

    /** Every bone as {@code flier} has the figure, in its own frame at its own size. */
    Map<Bone, Mat4> bones(final Flier flier) {
        final Optional<Reposed> reposed = flier.ground().reposed();
        if (reposed.isPresent()) {
            final double round = Math.max(-TURNS_HEAD, Math.min(TURNS_HEAD, reposed.get().look()));
            return reposed.get().lying() ? new Posed(proxy.sheet(), new Held().looking(round)).lying()
                    : new Posed(proxy.sheet(), gait.seated().looking(round)).seated();
        }
        final Aloft shown = flier.shown();
        final double speed = Math.hypot(shown.going().x(), shown.going().z()) / scale(flier);
        if (!flier.ground().afoot()) {
            return new Posed(proxy.sheet(), shown.thrust() > 0 ? gait.onJets(speed) : gait.inTheAir()).aloft();
        }
        final double gone = flier.ground().strode() / scale(flier);
        stride += Double.isNaN(walked) || gone < walked ? 0 : gait.turns(gone - walked, speed);
        walked = gone;
        return new Posed(proxy.sheet(), gait.walking(stride, speed)).onFeet(rise(flier, -1), rise(flier, 1));
    }

    /** How much higher the ground is under the foot of {@code side} than under the figure, at its own size. */
    private double rise(final Flier flier, final int side) {
        final Vec3 foot = placed(flier.shown(), joints.ankle(side).times(scale(flier)));
        return flier.ground().rise(foot.x(), foot.z()) / scale(flier);
    }

    /** How big it is drawn, of its own size. */
    private double scale(final Flier flier) {
        return flier.scale() * FULL / proxy.sheet().tall();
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
        return placed(flier.shown(), proxy.eyes().times(scale(flier)));
    }

    @Override
    public double head() {
        return proxy.eyes().y() * FULL / proxy.sheet().tall();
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
