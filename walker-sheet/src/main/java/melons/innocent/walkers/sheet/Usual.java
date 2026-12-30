package melons.innocent.walkers.sheet;

/**
 * The usual grown woman and the usual grown man: the sheets of their kind, which a person's own sheet differs from.
 * Round figures for an adult of middling height and build, from general knowledge and no survey.
 */
public record Usual() {

    /** The usual woman, 163 cm. */
    public HumanSheet woman() {
        return new HumanSheet("the usual woman", 163,
                new HumanSheet.Heights(152, 139, 133, 86, 45.5, 7),
                new HumanSheet.Lengths(28.5, 24, 17.5, 24),
                new HumanSheet.Widths(35, 17, 27, 20, 23, 17, 34, 20),
                new HumanSheet.Head(22, 14.5, 18.5),
                new HumanSheet.Thick(10, 8, 7, 15.5, 10), new Humans.Female());
    }

    /** The usual man, 176 cm. */
    public HumanSheet man() {
        return new HumanSheet("the usual man", 176,
                new HumanSheet.Heights(164.5, 150, 144, 92, 49.5, 8),
                new HumanSheet.Lengths(31, 26.5, 19, 26.5),
                new HumanSheet.Widths(39, 17, 31, 22, 28, 20, 33, 21),
                new HumanSheet.Head(23, 15.5, 19.5),
                new HumanSheet.Thick(11.5, 9.5, 8, 16, 11), new Humans.Male());
    }
}
