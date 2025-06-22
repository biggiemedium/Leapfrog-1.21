package dev.px.leapfrog.UI.Hud.API;

import net.minecraft.client.util.math.MatrixStack;

/**
 * Interface for elements that can render dummy/sample content
 * when in GUI mode and no real data is available
 */
public interface DummyRenderer {

    /**
     * Renders a sample/dummy version of the element
     * This should show what the element would look like with sample data
     *
     * @param matrices The matrix stack for rendering
     * @param mouseX   Mouse X position
     * @param mouseY   Mouse Y position
     * @param delta    Frame delta time
     */
    void renderDummy(MatrixStack matrices, double mouseX, double mouseY, float delta);

    /**
     * Whether this element should show dummy content when in GUI
     * Default implementation returns true
     *
     * @return true if dummy content should be rendered
     */
    default boolean shouldRenderDummy() {
        return true;
    }
}
