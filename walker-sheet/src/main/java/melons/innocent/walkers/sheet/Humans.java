package melons.innocent.walkers.sheet;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * The kinds of person there are: a human, male or female, for now; listed before anybody is made, so each person's
 * sheet is typed to their kind, and with room for more kinds beside these.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code Humans.md}.
 */
public record Humans() {

    /** The tree, read from its leaves. */
    public Taxonomy tree() {
        return new Taxonomy("humans", new Human(), List.of(new Male(), new Female()),
                Meanings.INSTANCE.beside(Humans.class));
    }

    public record Human() implements L0 {
    }

    public record Male() implements Leaf<Human> { public Human parent() { return new Human(); } }
    public record Female() implements Leaf<Human> { public Human parent() { return new Human(); } }
}
