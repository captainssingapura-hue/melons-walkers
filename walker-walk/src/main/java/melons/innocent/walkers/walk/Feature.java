package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.Optional;

/**
 * Something fitted to a person besides their skin, of the seed's: their eyes, brows, lashes or hair.
 *
 * @param folder  which it is, by its folder in the seed
 * @param picture the picture it wears, by its file in the seed
 * @param cut     whether it is there only where its picture is, and seen from both sides: hair, brows and lashes
 * @param told    the colour it is told, its picture then saying only how light each hair is; none, its picture's own
 * @param wet     whether it is wet, as an eye is
 * @param casts   whether what of it its picture fills casts a shadow, as hair does and a lash does not
 */
public record Feature(String folder, String picture, boolean cut, Optional<Vec3> told, boolean casts,
                      boolean wet) {

    /** One that is not wet. */
    public Feature(final String folder, final String picture, final boolean cut, final Optional<Vec3> told,
                   final boolean casts) {
        this(folder, picture, cut, told, casts, false);
    }

    /** The same, wet: as an eye is, with a sharp highlight on it and the lid's shade over its top. */
    public Feature wetted() {
        return new Feature(folder, picture, cut, told, casts, true);
    }

    /** One told its colour that casts no shadow. */
    public Feature(final String folder, final String picture, final boolean cut, final Optional<Vec3> told) {
        this(folder, picture, cut, told, false);
    }

    /** One in its picture's own colours. */
    public Feature(final String folder, final String picture, final boolean cut) {
        this(folder, picture, cut, Optional.empty(), false);
    }
}
