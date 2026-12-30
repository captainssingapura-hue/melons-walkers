package melons.innocent.walkers.proxy;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.walkers.sheet.HumanSheet;

import java.util.List;

/** A proxy from the hips down: a foot, a shin and a thigh to each leg, each joint where the sheet has it. */
record Lower(HumanSheet sheet) {

    private static final double FOOT_WIDE = 9.5;
    private static final double AHEAD = 0.22;

    void pieces(final List<Piece> all) {
        for (int side = -1; side <= 1; side += 2) {
            final String which = side < 0 ? "left " : "right ";
            final boolean left = side < 0;
            final double across = side * sheet.widths().hips() / 2;
            final double ankles = sheet.heights().ankles();
            final double knees = sheet.heights().knees();
            final double hips = sheet.heights().hips();
            all.add(new Piece(which + "foot", Sort.SHOES, left ? Bone.LEFT_FOOT : Bone.RIGHT_FOOT,
                    new Vec3(across, ankles / 2, sheet.lengths().foot() * AHEAD),
                    new Vec3(FOOT_WIDE, ankles, sheet.lengths().foot()), false));
            all.add(new Piece(which + "shin", Sort.BOTTOM, left ? Bone.LEFT_SHIN : Bone.RIGHT_SHIN,
                    new Vec3(across, (ankles + knees) / 2, 0),
                    new Vec3(sheet.thick().shin(), knees - ankles, sheet.thick().shin()), true));
            all.add(new Piece(which + "thigh", Sort.BOTTOM, left ? Bone.LEFT_THIGH : Bone.RIGHT_THIGH,
                    new Vec3(across, (knees + hips) / 2, 0),
                    new Vec3(sheet.thick().thigh(), hips - knees, sheet.thick().thigh()), true));
        }
    }
}
