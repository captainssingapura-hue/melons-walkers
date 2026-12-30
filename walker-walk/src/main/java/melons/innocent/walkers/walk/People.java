package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.body.Figure;
import melons.innocent.walkers.body.Made;
import melons.innocent.walkers.body.Measured;
import melons.innocent.walkers.body.Recipe;
import melons.innocent.walkers.proxy.Dress;
import melons.innocent.walkers.seed.Seed;
import melons.innocent.walkers.proxy.HumanProxy;
import melons.innocent.walkers.sheet.Usual;

import java.util.Locale;

/**
 * Who a walk is walked as, by a word: the usual {@code man} or the usual {@code woman}, each as their proxy in plain
 * colours of their own, or as themselves, made from the seed by the usual recipe of their sex.
 *
 * @param word which, as a walk's option says it
 */
public record People(String word) {

    /** As {@code -Dwalker=} says: the man unless said. */
    public People() {
        this(System.getProperty("walker", "man"));
    }

    /** The person picked, made from the seed by {@code made} and measured, in their proxy's colours. */
    public PersonFlier person(final Made made) {
        final boolean female = proxy().sheet().name().contains("woman");
        final Figure figure = made.figure(new Recipe(female));
        final String skin = System.getProperty("walker.skin", female ? "young_caucasian_female" : "young_asian_male");
        return new PersonFlier(figure, new Measured(figure).sheet(female ? "the made woman" : "the made man"), female,
                new Seed().picture("skins/" + skin + ".jpg"), proxy().dress());
    }

    /** The proxy picked; a word that is neither is refused. */
    public HumanProxy proxy() {
        return switch (word.trim().toLowerCase(Locale.ROOT)) {
            case "man" -> new HumanProxy(new Usual().man(),
                    new Dress(new Vec3(0.62, 0.44, 0.33), new Vec3(0.07, 0.06, 0.05)));
            case "woman" -> new HumanProxy(new Usual().woman(),
                    new Dress(new Vec3(0.86, 0.66, 0.54), new Vec3(0.16, 0.1, 0.07), new Vec3(0.72, 0.16, 0.2),
                            new Vec3(0.2, 0.2, 0.24), new Vec3(0.12, 0.1, 0.1)));
            default -> throw new IllegalArgumentException("a walker is man or woman, not " + word);
        };
    }
}
