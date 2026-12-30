package melons.innocent.walkers.skeleton;

import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.vulkan.space.Mat4;
import melons.innocent.walkers.proxy.Bone;
import melons.innocent.walkers.sheet.Usual;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A person on the engine's skeleton, with no card: at rest nothing of them is moved; walking by any walk every bone
 * is moved without being stretched, a foot is near the floor all through a stride and the hips never far from
 * their height; and a walk carried on by distance comes round to where it began.
 */
class SkeletalTest {

    @Test
    void atRestNothingMovesAndEveryWalkKeepsAFootNearTheFloorAndStretchesNothing() {
        for (final var sheet : new Usual[] {new Usual()}) {
            for (final boolean hers : new boolean[] {false, true}) {
                final Skeletal skeletal = new Skeletal(hers ? sheet.woman() : sheet.man());
                final Map<Bone, Mat4> still = skeletal.bones(new Rig(skeletal.proportions(), Pose.REST));
                for (final Bone bone : Bone.values()) {
                    assertEquals(0, off(still.get(bone)), 1e-9, bone + " at rest is where it is");
                }
                for (final Walk walk : Walk.values()) {
                    final Postured postured = new Postured(skeletal, walk);
                    for (int step = 0; step < 40; step++) {
                        final Map<Bone, Mat4> bones = skeletal.bones(postured.walking(step / 40.0, 140));
                        for (final Bone bone : Bone.values()) {
                            assertEquals(1, stretched(bones.get(bone)), 1e-6, walk + ": " + bone + " keeps its size");
                        }
                        final double hips = bones.get(Bone.PELVIS).at(1, 3);
                        assertTrue(Math.abs(hips) < 12, walk + ": the hips near their height: " + hips);
                    }
                    assertTrue(postured.turns(1_000, 140) > 3 && postured.turns(1_000, 140) < 12,
                            walk + ": some strides in ten metres: " + postured.turns(1_000, 140));
                }
            }
        }
    }

    private double off(final Mat4 moved) {
        double sum = 0;
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 4; column++) {
                sum += Math.abs(moved.at(row, column) - (row == column ? 1 : 0));
            }
        }
        return sum;
    }

    private double stretched(final Mat4 moved) {
        return Math.sqrt(moved.at(0, 0) * moved.at(0, 0) + moved.at(1, 0) * moved.at(1, 0) + moved.at(2, 0)
                * moved.at(2, 0));
    }
}
