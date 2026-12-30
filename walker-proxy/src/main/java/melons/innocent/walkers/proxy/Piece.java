package melons.innocent.walkers.proxy;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * One plain piece of a proxy: a box, or a short round column, so big and with its middle there, in the figure's own
 * frame. In centimetres; across to its right, up, and ahead the way it faces; the floor under its feet at nothing.
 *
 * @param name   what part of the body it is
 * @param sort   which sort of piece, for its colour
 * @param bone   which bone it follows
 * @param middle where its middle is
 * @param size   how big it is, across, up and along
 * @param round  whether it is a round column and no box
 */
public record Piece(String name, Sort sort, Bone bone, Vec3 middle, Vec3 size, boolean round) {

    /** What takes a box one unit each way, or a drum one unit across and high, to where it is. */
    public Mat4 stands() {
        return new Mat4(middle).times(new Sized(size.x(), size.y(), size.z()).matrix());
    }

    /** How high its top is. */
    public double top() {
        return middle.y() + size.y() / 2;
    }

    /** How high its foot is. */
    public double foot() {
        return middle.y() - size.y() / 2;
    }
}
