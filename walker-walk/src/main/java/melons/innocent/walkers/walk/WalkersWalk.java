package melons.innocent.walkers.walk;

import melons.innocent.testkit.umbrella.Figured;
import melons.innocent.testkit.umbrella.Subjects;
import melons.innocent.testkit.umbrella.UmbrellaBench;
import melons.innocent.walkers.body.Made;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * People and their proxies on the engine's bench for umbrella objects, gone about by the engine's own surface moves and
 * flight as its bots are: a table, rooms, a spiral ramp and furniture to walk among, climb, sit on and lie on. W S A
 * D, Shift to walk, Space to jump, F its jets, T to do what is offered, G the next offer, V the view from its own
 * eyes. In the bench's list of figures, after its own, are the usual man and woman as proxies and then a man and a
 * woman made from the seed, each taken by the engines as tall as their sheet says. {@code -Dwalker=woman} begins as
 * the woman, the man unless said; {@code -Dwalker.as=proxy} as the proxy, the made person unless said. It opens on
 * the furniture unless {@code -Dumbrella.subject=} says another.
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
        final Made made = new Made();
        final PersonFlier madeMan = new People("man").person(made);
        final PersonFlier madeWoman = new People("woman").person(made);
        final boolean proxied = "proxy".equals(System.getProperty("walker.as", "person").trim());
        final boolean hers = "woman".equals(System.getProperty("walker", "man").trim().toLowerCase(Locale.ROOT));
        if (System.getProperty("umbrella.figure") == null) {
            System.setProperty("umbrella.figure", String.valueOf(MAN + (hers ? 1 : 0) + (proxied ? 0 : 2)));
        }
        if (System.getProperty("umbrella.subject") == null) {
            System.setProperty("umbrella.subject", FURNITURE);
        }
        new UmbrellaBench("Walkers: people on the engine's bench", new Subjects().all(),
                List.of(new Figured("the usual man", man, man.share()),
                        new Figured("the usual woman", woman, woman.share()),
                        new Figured("a man made from the seed", madeMan, madeMan.share()),
                        new Figured("a woman made from the seed", madeWoman, madeWoman.share()))).opened();
    }
}
