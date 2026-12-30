package melons.innocent.walkers.proxy;

/**
 * How the leg and the arm of one side are held, in degrees: each nothing standing with the arms hanging.
 *
 * @param hip      how far forward the thigh is swung
 * @param knee     how far the knee is bent, the shin going back
 * @param shoulder how far forward the upper arm is swung
 * @param elbow    how far the elbow is bent, the forearm coming forward
 */
public record Limbs(double hip, double knee, double shoulder, double elbow) {
}
