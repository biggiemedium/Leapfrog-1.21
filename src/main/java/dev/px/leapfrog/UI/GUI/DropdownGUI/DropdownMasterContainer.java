package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Interfaces.IScroll;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public class DropdownMasterContainer implements IComponent, IScroll {

    private Vec2d position;
    private Draggable drag;
    private List<DropdownCategory> categories;
    private static final int CATEGORY_SPACING = 15;
    private static final float FRAME_SCALE_DELAY = 0.15f;
    private int hoveredCategoryIndex = -1;

    private static final float MAX_CATEGORY_HEIGHT_PERCENT = 0.8f;

    public DropdownMasterContainer(Vec2d position) {
        this.position = position;
        this.drag = new Draggable();
        this.categories = new ArrayList<>();
    }

    public void init() {
        this.categories.clear();
        int offset = 0;

        for (int i = 0; i < Type.values().length; i++) {
            Type type = Type.values()[i];
            DropdownCategory category = new DropdownCategory(type, new Vec2d(position.x + offset, position.y));

            float delay = i * FRAME_SCALE_DELAY;
            category.setScaleDelay(delay);

            this.categories.add(category);
            offset += 125;
        }
    }

    private int getMaxCategoryHeight() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return (int)(mc.getWindow().getScaledHeight() * MAX_CATEGORY_HEIGHT_PERCENT);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.drag.updateDragging(this.position, mouseX, mouseY);

        hoveredCategoryIndex = -1;

        for (int i = 0; i < categories.size(); i++) {
            DropdownCategory category = categories.get(i);
            if (category.isMouseOver(mouseX, mouseY)) {
                hoveredCategoryIndex = i;
                break;
            }
        }

        for (int i = 0; i < categories.size(); i++) {
            categories.get(i).setHovered(i == hoveredCategoryIndex);
            categories.get(i).render(context, mouseX, mouseY, delta);
        }
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta, double animProgress) {
        this.drag.updateDragging(this.position, mouseX, mouseY);
        long vg = NanoVGRenderer.getContext();

        hoveredCategoryIndex = -1;

        for (int i = 0; i < categories.size(); i++) {
            DropdownCategory category = categories.get(i);
            if (category.isMouseOver(mouseX, mouseY)) {
                hoveredCategoryIndex = i;
                break;
            }
        }

        for (int i = 0; i < categories.size(); i++) {
            DropdownCategory category = categories.get(i);
            float delay = category.getScaleDelay();

            double categoryProgress = calculateStaggeredProgress(animProgress, delay);
            float scale = (float) categoryProgress;

            category.setHovered(i == hoveredCategoryIndex);

            if (scale > 0.01f) {
                NanoVGRenderer.save(vg);

                Vec2d pos = category.getPosition();
                int width = category.getWidth();
                int height = category.getHeight();

                float centerX = (float) pos.x + width/2;
                float centerY = (float) pos.y + height/2;

                NanoVGRenderer.translate(vg, centerX, centerY);
                NanoVGRenderer.scale(vg, scale, scale);
                NanoVGRenderer.translate(vg, -centerX, -centerY);

                category.render(context, mouseX, mouseY, delta, vg);

                NanoVGRenderer.restore(vg);
            }
        }
    }

    private double calculateStaggeredProgress(double masterProgress, float delay) {
        if (masterProgress <= delay) return 0;

        double frameProgress = (masterProgress - delay) / (1.0 - delay);
        return Math.min(1.0, frameProgress);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (hoveredCategoryIndex >= 0 && hoveredCategoryIndex < categories.size()) {
            categories.get(hoveredCategoryIndex).mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        this.drag.dragging = false;

        for (DropdownCategory category : categories) {
            category.mouseReleased(mouseX, mouseY, button);
        }
    }

    /**
     * Handles mouse drag events for color pickers and sliders
     */
    public void mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (hoveredCategoryIndex >= 0 && hoveredCategoryIndex < categories.size()) {
            DropdownCategory category = categories.get(hoveredCategoryIndex);
            if (category.isExpanded()) {
                category.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
            }
        }

        // Also update general position for dragging the container itself
        if (this.drag.dragging) {
            this.setPosition(new Vec2d(
                    mouseX - this.drag.dragPositions.x,
                    mouseY - this.drag.dragPositions.y
            ));
        }
    }

    /**
     * Handles character typing events
     */
    public void onCharTyped(char chr, int modifiers) {
        if (hoveredCategoryIndex >= 0 && hoveredCategoryIndex < categories.size()) {
            categories.get(hoveredCategoryIndex).onCharTyped(chr, modifiers);
        }
    }

    /**
     * Handles key press events
     */
    public void onKeyPressed(int keyCode, int scanCode, int modifiers) {
        if (hoveredCategoryIndex >= 0 && hoveredCategoryIndex < categories.size()) {
            categories.get(hoveredCategoryIndex).onKeyPressed(keyCode, scanCode, modifiers);
        }
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (hoveredCategoryIndex >= 0 && hoveredCategoryIndex < categories.size()) {
            DropdownCategory category = categories.get(hoveredCategoryIndex);
            if (category.isExpanded()) {
                category.onScroll(mouseX, mouseY, horizontalAmount, verticalAmount);
            }
        }
    }

    /**
     * Handles mouse movement for scrollbar dragging
     */
    public void mouseMoved(double mouseX, double mouseY) {
        if (hoveredCategoryIndex >= 0 && hoveredCategoryIndex < categories.size()) {
            categories.get(hoveredCategoryIndex).mouseMoved(mouseX, mouseY);
        }
    }

    public Vec2d getPosition() {
        return position;
    }

    public void setPosition(Vec2d position) {
        Vec2d offset = new Vec2d(
                position.x - this.position.x,
                position.y - this.position.y
        );

        this.position = position;

        for (DropdownCategory category : categories) {
            category.setPosition(new Vec2d(
                    category.getPosition().x + offset.x,
                    category.getPosition().y + offset.y
            ));
        }
    }
}