package dev.px.leapfrog.UI.GUI.DropdownGUI.Settings;

import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

/**
 * Base class for dropdown setting buttons
 */
public abstract class DropdownSettingButton<T> extends SettingButton<T> {

    public static final float SETTING_HEIGHT = 18.0f;
    protected boolean hovered;
    protected static final float TEXT_SIZE = 10.0f;
    protected static final float NAME_PADDING = 6.0f;
    protected static final float CORNER_RADIUS = 3.0f;
    protected static final float PADDING_VERTICAL = 2.0f;

    public DropdownSettingButton(Vec2d position, Vec2d size, Setting<T> setting) {
        super(position, size, setting);
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        this.hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;

        if (hovered) {
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor bgColor = NVGColor.calloc(stack);
                bgColor.r(1.0f);
                bgColor.g(1.0f);
                bgColor.b(1.0f);
                bgColor.a(0.06f);

                NanoVG.nvgFillColor(vg, bgColor);
            }

            NanoVGRenderer.fill(vg);
        }

        renderSetting(context, mouseX, mouseY, delta, vg);
    }

    protected void renderSettingName(long vg, String name, float x, float y) {
        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, TEXT_SIZE);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(0.9f);
            textColor.g(0.9f);
            textColor.b(0.9f);
            textColor.a(0.9f);

            NanoVG.nvgFillColor(vg, textColor);
        }

        NanoVG.nvgText(vg, x, y, name);
    }

    /**
     * Get additional height needed for expanded elements
     * @return Height in pixels
     */
    public float getExpandedHeight() {
        return 0;
    }

    /**
     * Check if this setting is currently expanded
     * @return True if expanded
     */
    public boolean isExpanded() {
        return false;
    }

    /**
     * Returns true if this setting should consume key events with priority
     * Override in subclasses that need exclusive key handling (like listening keybinds)
     */
    public boolean shouldConsumePriority() {
        return false;
    }

    protected abstract void renderSetting(DrawContext context, int mouseX, int mouseY, float delta, long vg);

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        render(context, (int)mouseX, (int)mouseY, delta, NanoVGRenderer.getContext());
    }

    /**
     * Handle key typing events (for text input)
     * @param character The character typed
     * @param keyCode The key code
     */
    public void onTyped(char character, int keyCode) {
        // Override in subclasses that need typing
    }

    /**
     * Handles mouse movement for dragging sliders and color pickers
     * @param mouseX Mouse X position
     * @param mouseY Mouse Y position
     */
    public void mouseMoved(double mouseX, double mouseY) {
        // Base implementation - override in subclasses that need mouse movement tracking
    }
}