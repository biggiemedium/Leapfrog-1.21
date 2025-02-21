package dev.px.leapfrog.Util.Render.ESP;

import dev.px.leapfrog.Util.Math.MathUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.util.Window;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.BufferUtils;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractESP {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();
    protected static final Frustum frustum = new Frustum(new Matrix4f(), new Matrix4f());
    protected static final FloatBuffer windPos = BufferUtils.createFloatBuffer(4);

    protected final Camera camera;
    protected final Window window;

    public AbstractESP() {
        this.camera = mc.gameRenderer.getCamera();
        this.window = mc.getWindow();
    }

    protected Vector3f projectOn2D(float x, float y, float z) {
        int scaleFactor = (int) window.getScaleFactor();

        Matrix4f modelView = new Matrix4f();
        Matrix4f projection = new Matrix4f();

        modelView.set(mc.gameRenderer.getCamera().getRotation());
        projection.set(mc.gameRenderer.getBasicProjectionMatrix(mc.options.getFov().getValue()));

        int[] viewport = {0, 0, window.getFramebufferWidth(), window.getFramebufferHeight()};

        Vector4f pos = new Vector4f(x, y, z, 1.0f);
        pos.mul(modelView);
        pos.mul(projection);

        if (pos.w > 0.0f) {
            pos.x = pos.x / pos.w;
            pos.y = pos.y / pos.w;
            pos.z = pos.z / pos.w;

            float screenX = (viewport[2] * (pos.x + 1.0f)) / 2.0f;
            float screenY = (viewport[3] * (1.0f - pos.y)) / 2.0f;

            return new Vector3f(screenX / scaleFactor, screenY / scaleFactor, pos.z);
        }

        return null;
    }

    protected Vec3d getInterpolatedPos(Vec3d start, Vec3d end, float partialTicks) {
        return new Vec3d(
                MathUtil.interpolate(start.x, end.x, partialTicks),
                MathUtil.interpolate(start.y, end.y, partialTicks),
                MathUtil.interpolate(start.z, end.z, partialTicks)
        );
    }

    protected List<Vector3f> getBoundingBoxVertices(Box box) {
        List<Vector3f> vectors = new ArrayList<>();

        vectors.add(new Vector3f((float) box.minX, (float) box.minY, (float) box.minZ));
        vectors.add(new Vector3f((float) box.minX, (float) box.maxY, (float) box.minZ));
        vectors.add(new Vector3f((float) box.maxX, (float) box.minY, (float) box.minZ));
        vectors.add(new Vector3f((float) box.maxX, (float) box.maxY, (float) box.minZ));
        vectors.add(new Vector3f((float) box.minX, (float) box.minY, (float) box.maxZ));
        vectors.add(new Vector3f((float) box.minX, (float) box.maxY, (float) box.maxZ));
        vectors.add(new Vector3f((float) box.maxX, (float) box.minY, (float) box.maxZ));
        vectors.add(new Vector3f((float) box.maxX, (float) box.maxY, (float) box.maxZ));

        return vectors;
    }

    protected Vector4f get2DPositions(List<Vector3f> vertices) {
        Vector4f positions = new Vector4f(Float.MAX_VALUE, Float.MAX_VALUE, -1.0f, -1.0f);

        for (Vector3f vertex : vertices) {
            Vector3f projected = projectOn2D(vertex.x, vertex.y, vertex.z);

            if (projected != null && projected.z >= 0.0f && projected.z < 1.0f) {
                positions.x = Math.min(projected.x, positions.x);
                positions.y = Math.min(projected.y, positions.y);
                positions.z = Math.max(projected.x, positions.z);
                positions.w = Math.max(projected.y, positions.w);
            }
        }

        return positions;
    }
}