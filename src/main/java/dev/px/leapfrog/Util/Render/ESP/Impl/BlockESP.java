package dev.px.leapfrog.Util.Render.ESP.Impl;

import dev.px.leapfrog.Util.Render.ESP.AbstractESP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.List;

public class BlockESP extends AbstractESP {

    public boolean isInView(BlockPos pos) {
        camera.update(mc.world, mc.player,
                mc.options.getPerspective().isFirstPerson(),
                mc.options.getPerspective().isFrontView(),
                mc.getRenderTickCounter().getTickDelta(false));

        return frustum.isVisible(new Box(pos));
    }

    public Vector4f getBlockPositionsOn2D(BlockPos pos) {
        Vec3d renderPos = Vec3d.of(pos).subtract(camera.getPos());

        Box bb = new Box(
                renderPos.x,
                renderPos.y,
                renderPos.z,
                renderPos.x + 1,
                renderPos.y + 1,
                renderPos.z + 1
        ).expand(0.002);

        List<Vector3f> vertices = getBoundingBoxVertices(bb);
        return get2DPositions(vertices);
    }

    public Vector4f getCustomBlockPositionsOn2D(BlockPos pos, Box customBB) {
        Vec3d renderPos = Vec3d.of(pos).subtract(camera.getPos());

        Box bb = customBB.offset(renderPos);

        List<Vector3f> vertices = getBoundingBoxVertices(bb);
        return get2DPositions(vertices);
    }
}
