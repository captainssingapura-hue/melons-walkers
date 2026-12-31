package melons.innocent.walkers.body;

import melons.innocent.walkers.proxy.Bone;

/**
 * Which of a proxy's bones each bone of the standard body goes with: the proxy is held by thirteen, the body by many
 * more, and every one of the body's is moved as one of the proxy's is.
 */
public record Bound() {

    /** The proxy's bone that the body's bone called {@code name} goes with. */
    public Bone by(final String name) {
        final boolean left = name.endsWith(".L");
        if (name.startsWith("upperleg")) {
            return left ? Bone.LEFT_THIGH : Bone.RIGHT_THIGH;
        }
        if (name.startsWith("lowerleg")) {
            return left ? Bone.LEFT_SHIN : Bone.RIGHT_SHIN;
        }
        if (name.startsWith("foot")) {
            return left ? Bone.LEFT_FOOT : Bone.RIGHT_FOOT;
        }
        if (name.startsWith("toe")) {
            return left ? Bone.LEFT_TOES : Bone.RIGHT_TOES;
        }
        if (name.startsWith("upperarm")) {
            return left ? Bone.LEFT_UPPER_ARM : Bone.RIGHT_UPPER_ARM;
        }
        if (name.startsWith("lowerarm")) {
            return left ? Bone.LEFT_FOREARM : Bone.RIGHT_FOREARM;
        }
        if (name.startsWith("wrist") || name.startsWith("finger") || name.startsWith("metacarpal")) {
            return left ? Bone.LEFT_HAND : Bone.RIGHT_HAND;
        }
        if (name.equals("root") || name.startsWith("pelvis")) {
            return Bone.PELVIS;
        }
        if (name.equals("spine05") || name.equals("spine04")) {
            return Bone.ABDOMEN;
        }
        if (name.startsWith("neck")) {
            return Bone.NECK;
        }
        if (name.startsWith("spine") || name.startsWith("breast") || name.startsWith("clavicle")
                || name.startsWith("shoulder")) {
            return Bone.CHEST;
        }
        // the head and everything of the face
        return Bone.HEAD;
    }

    /** Whether {@code bone} is of an arm, which the standard body holds out and a person standing lets hang. */
    public boolean ofAnArm(final Bone bone) {
        return bone == Bone.LEFT_UPPER_ARM || bone == Bone.LEFT_FOREARM || bone == Bone.LEFT_HAND
                || bone == Bone.RIGHT_UPPER_ARM || bone == Bone.RIGHT_FOREARM || bone == Bone.RIGHT_HAND;
    }
}
