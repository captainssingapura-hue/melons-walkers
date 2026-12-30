package melons.innocent.walkers.walk;

import melons.innocent.walkers.seed.Seed;

/**
 * A picture of hair as how light each strand is and no more: its darkest strand dark and its lightest light, whatever
 * colour the picture was painted in. So a head of hair told any colour keeps its strands; a pale picture read as it
 * is leaves none to see.
 *
 * @param picture the hair's own picture
 */
record Strands(Seed.Pixels picture) {

    /** How light the darkest strand is left, of the lightest; and how solid a point is that counts as hair, of 255. */
    private static final double DARKEST = 0.38;
    private static final int THERE = 60;

    /** The picture in greys, as solid everywhere as it was. */
    Seed.Pixels evened() {
        final int[] points = picture.points();
        double low = 1;
        double high = 0;
        for (final int point : points) {
            if ((point >>> 24) >= THERE) {
                low = Math.min(low, light(point));
                high = Math.max(high, light(point));
            }
        }
        final double spread = Math.max(1e-6, high - low);
        final int[] evened = new int[points.length];
        for (int at = 0; at < points.length; at++) {
            final double share = Math.clamp((light(points[at]) - low) / spread, 0, 1);
            final int grey = (int) Math.round(255 * (DARKEST + (1 - DARKEST) * share));
            evened[at] = (points[at] & 0xff000000) | grey << 16 | grey << 8 | grey;
        }
        return new Seed.Pixels(picture.width(), picture.height(), evened);
    }

    private double light(final int point) {
        return (0.3 * (point >> 16 & 0xff) + 0.59 * (point >> 8 & 0xff) + 0.11 * (point & 0xff)) / 255;
    }
}
