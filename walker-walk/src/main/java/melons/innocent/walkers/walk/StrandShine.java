package melons.innocent.walkers.walk;

import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Direction;
import com.example.fxsuite.vulkan.term.Eyeward;
import com.example.fxsuite.vulkan.term.Level;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Sunward;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.term.Upon;

/**
 * The shine of a head of hair: light glancing off strands that lie side by side, so not a spot but a band lying
 * across them, where a strand is square to the way midway between the sun and the eye. A strand is taken to hang:
 * to lie along its head of hair the way that is most nearly straight down. The band is the hair's own colour made
 * paler, broken by how light each strand is, and only on the side the sun is on.
 *
 * <p>It does not know of shade: hair in a building's shadow shines by it too, which is why it is kept faint.
 *
 * @param narrow how narrow the band is: the more, the narrower
 * @param strong how bright it is, of the sun's own light on the hair
 */
record StrandShine(double narrow, double strong) {

    /** How much paler than the hair the band is. */
    private static final double PALER = 0.3;

    /** A band as wide and as bright as hair's is. */
    StrandShine() {
        this(70, 0.018);
    }

    /** The shine as light the hair gives besides what it is lit by, {@code light} being how light a strand is. */
    Colour shine(final Real light) {
        final Direction faces = new Upon().out();
        final Direction up = new Level().out();
        // along the hair, as nearly down as its surface lets it lie
        final Direction strand = faces.crossed(up.crossed(faces)).unit();
        final Direction toSun = new Sunward().way();
        final Direction midway = toSun.mixed(new Eyeward().way(), new Real(0.5)).unit();
        final Real along = strand.dot(midway);
        final Real band = new Real(1).less(along.times(along)).most(new Real(0)).raised(narrow);
        final Real sunny = faces.dot(toSun).plus(new Real(0.25)).held(0, 1);
        return new Tint().colour().mixed(new Colour(1, 1, 1), new Real(PALER)).lit(new Sunward().light())
                .scaled(band.times(sunny).times(light).times(strong));
    }
}
