package melons.innocent.walkers.walk;

import melons.innocent.testkit.umbrella.Figured;
import melons.innocent.testkit.umbrella.Subjects;
import melons.innocent.testkit.umbrella.UmbrellaBench;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * People's proxies on the engine's bench for umbrella objects, gone about by the engine's own surface moves and
 * flight as its bots are: a table, rooms, a spiral ramp and furniture to walk among, climb, sit on and lie on. W S A
 * D, Shift to walk, Space to jump, F its jets, T to do what is offered, G the next offer, V the view from its own
 * eyes. The usual man and the usual woman are in the bench's list of figures after its own, each taken by the engines
 * as tall as their sheet says; {@code -Dwalker=woman} begins as the woman, the man unless said. It opens on the
 * furniture unless {@code -Dumbrella.subject=} says another.
 */
public final class WalkersWalk {

    /** Where the man is in the bench's list of figures: after the bot, the dog and the two robots. */
    private static final int MAN = 5;
    private static final String FURNITURE = "4";

    private WalkersWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final ProxyFlier man = new ProxyFlier(new People("man").proxy());
        final ProxyFlier woman = new ProxyFlier(new People("woman").proxy());
        final boolean hers = "woman".equals(System.getProperty("walker", "man").trim().toLowerCase(Locale.ROOT));
        if (System.getProperty("umbrella.figure") == null) {
            System.setProperty("umbrella.figure", String.valueOf(hers ? MAN + 1 : MAN));
        }
        if (System.getProperty("umbrella.subject") == null) {
            System.setProperty("umbrella.subject", FURNITURE);
        }
        new UmbrellaBench("Walkers: people's proxies on the engine's bench", new Subjects().all(),
                List.of(new Figured("the usual man", man, man.share()),
                        new Figured("the usual woman", woman, woman.share()))).opened();
    }
}
