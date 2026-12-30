package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.body.Figure;
import melons.innocent.walkers.body.Made;
import melons.innocent.walkers.body.Measured;
import melons.innocent.walkers.body.Recipe;
import melons.innocent.walkers.proxy.Dress;
import melons.innocent.walkers.seed.Seed;
import melons.innocent.walkers.sheet.Humans;
import melons.innocent.walkers.skeleton.Walk;

import java.util.ArrayList;
import java.util.List;

/**
 * One person to be made and walked: what they are called, the recipe of their body, which of the seed's skins they
 * wear, and the walk they walk by.
 *
 * @param name   what they are called
 * @param recipe their body's recipe
 * @param skin   the seed's skin they wear, by its file's name
 * @param walk   the walk they walk by
 * @param hair   the seed's head of hair they have, by its name; none, bald
 * @param eyes   the colour of their eyes: brown, blue or green
 */
public record Cast(String name, Recipe recipe, String skin, Walk walk, String hair, String eyes) {

    /** The same person walking by {@code other}. */
    public Cast walking(final Walk other) {
        return new Cast(name, recipe, skin, other, hair, eyes);
    }

    /** Them, made from the seed by {@code made}, measured into their sheet, as a figure a flight draws. */
    public PersonFlier person(final Made made) {
        final Figure figure = made.figure(recipe);
        return new PersonFlier(figure, new Measured(figure).sheet(name, recipe.female() ? new Humans.Female()
                : new Humans.Male()), recipe.female(), new Seed().picture("skins/" + skin + ".jpg"),
                new Dress(new Vec3(0.7, 0.52, 0.4), new Vec3(0.1, 0.08, 0.06)), walk, features());
    }

    /** What is fitted to them besides their skin: eyes, brows, lashes, and hair if they have any. */
    private List<Feature> features() {
        final List<Feature> all = new ArrayList<>(List.of(
                // an eye has a clear shell over its iris, which its picture leaves empty: cut out, so the iris shows
                new Feature("eyes/high-poly", "eyes/" + eyes + ".png", true),
                new Feature("eyebrows/eyebrow001", "eyebrows/eyebrow001/colour.png", true),
                new Feature("eyelashes/eyelashes01", "eyelashes/eyelashes01/colour.png", true)));
        if (!hair.isEmpty()) {
            all.add(new Feature("hair/" + hair, "hair/" + hair + "/colour.png", true));
        }
        return all;
    }
}
