package melons.innocent.walkers.proxy;

import melons.innocent.core.posture.Biped;
import melons.innocent.walkers.sheet.HumanSheet;

/**
 * A simple gait for a person, as the walks' bots have one: how they hold themselves so far through their stride at
 * some speed, and in the air, on jets, seated and lying. The legs swing as far as the stride is long, so the feet
 * keep nearly to the ground they are on, but they are not planted. It keeps nothing: the same asking gives the same
 * holding. Speeds in centimetres a second, at the person's own size.
 *
 * @param sheet whose gait
 */
public record Gait(HumanSheet sheet) {

    /** How fast a man of 188 cm walks and runs in the engines that move a figure, which a person's pace is told by. */
    private static final double WALKS = 320;
    private static final double RUNS = 760;
    private static final double FULL = 188;
    private static final double MOVING = 60;
    private static final double WIDEST = 0.72;

    /** How much of a run {@code speed} is: nothing at a walk or slower, one at a run. */
    public double pace(final double speed) {
        final double full = speed * FULL / sheet.tall();
        return Math.max(0, Math.min(1, (full - WALKS) / (RUNS - WALKS)));
    }

    /** How many turns of the gait, two steps each, going {@code distance} at {@code speed} is. */
    public double turns(final double distance, final double speed) {
        final Biped sized = sheet.biped();
        return distance / sized.stride(pace(speed));
    }

    /** Walking or running at {@code speed}, so many {@code turns} through the gait; standing, where it hardly goes. */
    public Held walking(final double turns, final double speed) {
        final double pace = pace(speed);
        final double moving = Math.min(1, speed / MOVING);
        final double leg = sheet.heights().hips() - sheet.heights().ankles();
        final double swing = moving * Math.toDegrees(Math.asin(Math.min(WIDEST,
                sheet.biped().stride(pace) / (4 * leg))));
        final double at = 2 * Math.PI * turns;
        final double knees = moving * (38 + 50 * pace);
        final double elbow = moving * (10 + 55 * pace);
        final double arms = 0.75 + 0.35 * pace;
        return new Held(0, moving * (2 + 9 * pace), 0,
                new Limbs(swing * Math.sin(at), moving * 4 + knees * Math.max(0, Math.cos(at)),
                        -arms * swing * Math.sin(at), elbow),
                new Limbs(-swing * Math.sin(at), moving * 4 + knees * Math.max(0, -Math.cos(at)),
                        arms * swing * Math.sin(at), elbow));
    }

    /** In the air, neither rising by jets nor on anything: the legs a little gathered, the arms out before it. */
    public Held inTheAir() {
        return new Held(0, 6, 0, new Limbs(22, 40, 25, 35), new Limbs(4, 28, 18, 35));
    }

    /** On jets, going over the ground at {@code speed}: pitched the way it goes, legs trailing, arms back. */
    public Held onJets(final double speed) {
        final double going = Math.min(1, speed / 1_500);
        return new Held(8 + 30 * going, 0, 0, new Limbs(-6, 14, -22, 12), new Limbs(-10, 22, -22, 12));
    }

    /** Seated, the thighs level and the shins hanging, the hands on the thighs. */
    public Held seated() {
        return new Held(0, 0, 0, new Limbs(90, 90, 22, 62), new Limbs(90, 90, 22, 62));
    }
}
