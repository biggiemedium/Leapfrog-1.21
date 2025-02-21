package dev.px.leapfrog.Util.Render.ESP.Impl;

import dev.px.leapfrog.Util.Render.ESP.AbstractESP;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.List;

public class EntityESP extends AbstractESP {

    public boolean isInView(Entity entity) {
        camera.update(mc.world, entity,
                mc.options.getPerspective().isFirstPerson(),
                mc.options.getPerspective().isFrontView(),
                mc.getRenderTickCounter().getLastFrameDuration());

        return frustum.isVisible(entity.getBoundingBox());
    }

    public Vector4f getEntityPositionsOn2D(Entity entity) {
        float partialTicks = mc.getRenderTickCounter().getLastFrameDuration();

        Vec3d renderPos = new Vec3d(
                entity.prevX + (entity.getX() - entity.prevX) * partialTicks,
                entity.prevY + (entity.getY() - entity.prevY) * partialTicks,
                entity.prevZ + (entity.getZ() - entity.prevZ) * partialTicks
        );

        // Account for camera offset
        renderPos = renderPos.subtract(camera.getPos());

        // Create bounding box
        double width = entity.getWidth() / 1.5;
        Box bb = new Box(
                renderPos.x - width,
                renderPos.y,
                renderPos.z - width,
                renderPos.x + width,
                renderPos.y + entity.getHeight() + (entity.isSneaking() ? -0.3 : 0.18),
                renderPos.z + width
        ).expand(0.15);

        // Get vertices and project
        List<Vector3f> vertices = getBoundingBoxVertices(bb);
        return get2DPositions(vertices);
    }

    protected Vec3d getInterpolatedPosition(Entity entity, float partialTicks) {
        return new Vec3d(
                lerp(partialTicks, entity.prevX, entity.getX()),
                lerp(partialTicks, entity.prevY, entity.getY()),
                lerp(partialTicks, entity.prevZ, entity.getZ())
        );
    }

    private double lerp(float delta, double start, double end) {
        return start + (end - start) * delta;
    }
}