package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.scene.Scene;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.TestKit;
import melons.innocent.testkit.umbrella.AtWork;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * A person's proxy walked about level ground by the engine's own surface moves and flight, as the walks' bots are:
 * W S A D, Shift to walk, Space to jump, F its jets, V the view from its own eyes. {@code -Dwalker=woman} walks the
 * usual woman; the usual man unless said.
 */
public final class WalkersWalk {

    private WalkersWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final ProxyFlier figure = new ProxyFlier(new People().proxy());
        final InScene setting = new InScene(new Scene());
        setting.sized(figure.share());
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting)));
        // it begins on its feet, and is the figure drawn at rest too
        walking.sent(new Vec3(0, 0, 0), 0);
        walking.worn(1);
        new TestKit("Walkers: a person's proxy, walked by the engine", new BaseMap())
                .walked(new AtWork(setting, walking, scene -> { }).told(new Flying((x, z) -> 0,
                        System.getProperty("bench.at", "0,0,0,1"), new KeptOut(setting), walking,
                        Optional.of(figure))));
    }
}
