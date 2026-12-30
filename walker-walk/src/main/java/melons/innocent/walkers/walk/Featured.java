package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Print;
import com.example.fxsuite.vulkan.form.Bending;
import com.example.fxsuite.vulkan.form.Layers;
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
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.walkers.body.Figure;
import melons.innocent.walkers.body.Fitted;
import melons.innocent.walkers.body.Skinned;
import melons.innocent.walkers.proxy.Sort;
import melons.innocent.walkers.seed.Seed;

import java.util.ArrayList;
import java.util.List;

/**
 * A person's eyes, brows, lashes and hair on the card: each fitted to their body, bending with it, and wearing its
 * own picture; hair, brows and lashes there only where their pictures are.
 */
final class Featured implements AutoCloseable {

    private static final double SHINE = 0.35;
    private static final double DULL = 0.08;

    private final Looked whole;
    private final Looked cut;
    private final List<Feature> features;
    private final List<Shaped> shapes = new ArrayList<>();
    private final List<Print> prints = new ArrayList<>();
    private final List<Copies> once = new ArrayList<>();

    /** {@code features}, fitted to {@code figure}, on {@code card}. */
    Featured(final Card card, final Laid laid, final Figure figure, final List<Feature> features) {
        this.features = List.copyOf(features);
        final Laid pictured = laid.picturing(true);
        final Point on = new Seen().at();
        final Pictured worn = new Pictured(0, on.across(), new Real(1).less(on.up()));
        this.whole = new Looked(card, new Look(pictured, new Surface(worn.colour(), List.of(), new Colour(SHINE,
                SHINE, SHINE), 60)));
        this.cut = new Looked(card, new Look(pictured, new Surface(worn.colour(), List.of(), new Colour(DULL, DULL,
                DULL), 12).onlyWhere(worn.solid())));
        final Seed seed = new Seed();
        for (final Feature feature : features) {
            final Skinned.Part part = new Fitted(figure, seed, feature.folder()).part(Sort.HAIR, feature.cut());
            shapes.add(new Shaped(card, new Bending(laid.point(), part.mesh(), part.follows())));
            final Seed.Pixels picture = seed.picture(feature.picture());
            final Print print = card.print(new Layers(picture.width(), picture.height(), List.of(picture.points())));
            prints.add(print);
            // what is cut out of a picture is solid all over to a ray: a lash would put the eye under it in the
            // dark. So it is drawn as the one copy of itself that stands for no ray
            once.add(card.copies(pictured, 1).standing(!feature.cut()).filled(List.of(pictured.copied(new Mat4(),
                    print.place()))));
        }
    }

    /** All of them bent as {@code pose} holds the body: card work, so in no pass. */
    void bent(final List<Mat4> pose) {
        shapes.forEach(shape -> shape.bent(pose));
    }

    /** All of them drawn, the person standing as {@code stands} says. */
    void drawn(final Pass pass, final Camera camera, final Mat4 stands) {
        for (int one = 0; one < shapes.size(); one++) {
            (features.get(one).cut() ? cut : whole).drawn(pass, shapes.get(one), stands, camera, 1,
                    new Vec3(1, 1, 1), once.get(one));
        }
    }

    @Override
    public void close() {
        once.forEach(Copies::close);
        shapes.forEach(Shaped::close);
        prints.forEach(Print::close);
        whole.close();
        cut.close();
    }
}
