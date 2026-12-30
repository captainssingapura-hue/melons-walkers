package melons.innocent.walkers.proxy;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.sheet.HumanSheet;

import java.util.List;

/**
 * A proxy from the hips up: the trunk in three blocks, the neck, the head with its hair and eyes, and an upper arm,
 * a forearm and a hand to each arm, hanging. Its sleeves are short: the forearms and hands are bare.
 */
record Upper(HumanSheet sheet) {

    private static final double UNDER = 7;
    private static final double OVER = 4;
    private static final double PELVIS = 0.3;
    private static final double WAIST = 0.58;
    private static final double EYE = 2.2;
    private static final double PALM = 8;
    private static final double FLAT = 3.6;

    void pieces(final List<Piece> all) {
        trunk(all);
        head(all);
        for (int side = -1; side <= 1; side += 2) {
            arm(all, side);
        }
    }

    private void trunk(final List<Piece> all) {
        final double hips = sheet.heights().hips();
        final double span = sheet.heights().shoulders() - hips;
        final double low = hips - UNDER;
        final double belt = hips + PELVIS * span;
        final double ribs = hips + WAIST * span;
        final double top = sheet.heights().shoulders() + OVER;
        all.add(block("pelvis", Sort.BOTTOM, Bone.PELVIS, low, belt, sheet.widths().pelvis(),
                sheet.widths().pelvisDeep()));
        all.add(block("waist", Sort.TOP, Bone.CHEST, belt, ribs, sheet.widths().waist(), sheet.widths().waistDeep()));
        all.add(block("chest", Sort.TOP, Bone.CHEST, ribs, top, sheet.widths().chest(), sheet.widths().chestDeep()));
    }

    private void head(final List<Piece> all) {
        final HumanSheet.Head head = sheet.head();
        final double chin = sheet.tall() - head.tall();
        final double neck = sheet.thick().neck();
        all.add(new Piece("neck", Sort.SKIN, Bone.HEAD, new Vec3(0,
                (sheet.heights().shoulders() + chin) / 2 + OVER / 2, 0),
                new Vec3(neck, chin - sheet.heights().shoulders() + OVER, neck), true));
        final double hairline = sheet.tall() - head.tall() * 0.22;
        all.add(new Piece("head", Sort.SKIN, Bone.HEAD, new Vec3(0, (chin + hairline) / 2, 0),
                new Vec3(head.wide(), hairline - chin, head.deep()), true));
        all.add(new Piece("hair", Sort.HAIR, Bone.HEAD, new Vec3(0, (hairline + sheet.tall()) / 2, -head.deep() * 0.04),
                new Vec3(head.wide() + 1, sheet.tall() - hairline, head.deep() + 1), true));
        for (int side = -1; side <= 1; side += 2) {
            all.add(new Piece(side < 0 ? "left eye" : "right eye", Sort.EYES, Bone.HEAD,
                    new Vec3(side * head.wide() * 0.21, sheet.heights().eyes(), head.deep() / 2 - EYE * 0.3),
                    new Vec3(EYE * 1.4, EYE * 0.7, EYE), false));
        }
    }

    private void arm(final List<Piece> all, final int side) {
        final String which = side < 0 ? "left " : "right ";
        final double across = side * (sheet.widths().shoulders() / 2 + sheet.thick().upperArm() * 0.35);
        final double shoulder = sheet.heights().shoulders();
        final double elbow = shoulder - sheet.lengths().upperArm();
        final double wrist = sheet.wrists();
        all.add(new Piece(which + "upper arm", Sort.TOP,
                side < 0 ? Bone.LEFT_UPPER_ARM : Bone.RIGHT_UPPER_ARM, new Vec3(across,
                        (shoulder + OVER + elbow) / 2, 0),
                new Vec3(sheet.thick().upperArm(), shoulder + OVER - elbow, sheet.thick().upperArm()), true));
        all.add(new Piece(which + "forearm", Sort.SKIN, side < 0 ? Bone.LEFT_FOREARM : Bone.RIGHT_FOREARM,
                new Vec3(across, (elbow + wrist) / 2, 0),
                new Vec3(sheet.thick().forearm(), elbow - wrist, sheet.thick().forearm()), true));
        all.add(new Piece(which + "hand", Sort.SKIN, side < 0 ? Bone.LEFT_FOREARM : Bone.RIGHT_FOREARM,
                new Vec3(across, wrist - sheet.lengths().hand() / 2, 0),
                new Vec3(FLAT, sheet.lengths().hand(), PALM), false));
    }

    /** A block of the trunk from {@code low} to {@code high}, so wide and deep. */
    private Piece block(final String name, final Sort sort, final Bone bone, final double low,
            final double high, final double wide,
                        final double deep) {
        return new Piece(name, sort, bone, new Vec3(0, (low + high) / 2, 0), new Vec3(wide, high - low, deep), false);
    }
}
