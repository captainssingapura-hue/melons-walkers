package melons.innocent.walkers.walk;

/**
 * Something fitted to a person besides their skin, of the seed's: their eyes, brows, lashes or hair.
 *
 * @param folder  which it is, by its folder in the seed
 * @param picture the picture it wears, by its file in the seed
 * @param cut     whether it is there only where its picture is, and seen from both sides: hair, brows and lashes
 */
public record Feature(String folder, String picture, boolean cut) {
}
