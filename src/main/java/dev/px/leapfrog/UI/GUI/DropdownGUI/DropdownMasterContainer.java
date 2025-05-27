package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Interfaces.IScroll;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Main container for the dropdown GUI that manages tabs and content
 */
public class DropdownMasterContainer implements IComponent, IScroll {

    private Vec2d position;
    private Draggable drag;

    private TabSelector tabSelector;
    public Map<Type, DropdownCategory> moduleCategories;
    public ElementCategory elementCategory;
    private ThemeSelector themeSelector;
    private HudEditorPanel hudEditorPanel;

    private int activeTabIndex = 0;
    private int hoveredCategoryIndex = -1;

    private static final int CATEGORY_SPACING = 12;
    private static final float FRAME_SCALE_DELAY = 0.15f;
    private static final float TAB_BAR_HEIGHT = 22f;
    private static final float TAB_CONTENT_PADDING = 10f;
    private static final float CONTAINER_WIDTH = 650f;

    /**
     * Creates the master container
     */
    public DropdownMasterContainer(Vec2d position) {
        this.position = position;
        this.drag = new Draggable();
        this.moduleCategories = new LinkedHashMap<>();

        MinecraftClient mc = MinecraftClient.getInstance();

        // Initialize tab selector with reduced height and centered position
        this.tabSelector = new TabSelector(
                new Vec2d(0, position.y), // X position is handled in TabSelector
                0, // Width is calculated in TabSelector
                TAB_BAR_HEIGHT,
                "Modules", "HUD Elements", "Themes", "HUD Editor"
        );

        // Initialize element category
        this.elementCategory = new ElementCategory(
                "HUD Elements",
                new Vec2d(position.x, position.y + TAB_BAR_HEIGHT + TAB_CONTENT_PADDING)
        );

        // Initialize theme selector
        this.themeSelector = new ThemeSelector(
                new Vec2d(position.x, position.y + TAB_BAR_HEIGHT + TAB_CONTENT_PADDING),
                CONTAINER_WIDTH
        );

        this.hudEditorPanel = new HudEditorPanel(
                new Vec2d(position.x, position.y + TAB_BAR_HEIGHT + TAB_CONTENT_PADDING),
                CONTAINER_WIDTH
        );

        // Set tab change callback
        this.tabSelector.setOnTabSelected(index -> {
            activeTabIndex = index;
        });
    }

    /**
     * Initialize components
     */
    public void init() {
        initModuleCategories();
    }

    /**
     * Initialize module categories
     */
    private void initModuleCategories() {
        moduleCategories.clear();
        List<Type> availableTypes = new ArrayList<>();

        for (Type type : Type.values()) {
            availableTypes.add(type);
        }

        float totalWidth = availableTypes.size() * 115f + (availableTypes.size() - 1) * CATEGORY_SPACING;
        float startX = (float)position.x + (CONTAINER_WIDTH - totalWidth) / 2;
        float y =(float) position.y + TAB_BAR_HEIGHT + TAB_CONTENT_PADDING;

        for (int i = 0; i < availableTypes.size(); i++) {
            Type type = availableTypes.get(i);
            float x = startX + i * (115f + CATEGORY_SPACING);

            Vec2d categoryPosition = new Vec2d(x, y);
            DropdownCategory category = new DropdownCategory(type, categoryPosition);
            category.setScaleDelay(i * FRAME_SCALE_DELAY);

            moduleCategories.put(type, category);
        }
    }

    /**
     * Update positions of all components
     */
    private void updatePositions() {
        // TabSelector will handle horizontal centering internally
        tabSelector.setPosition(new Vec2d(0, position.y));

        elementCategory.setPosition(
                new Vec2d(position.x, position.y + TAB_BAR_HEIGHT + TAB_CONTENT_PADDING)
        );

        themeSelector.setPosition(
                new Vec2d(position.x, position.y + TAB_BAR_HEIGHT + TAB_CONTENT_PADDING)
        );

        hudEditorPanel.setPosition(
                new Vec2d(position.x, position.y + TAB_BAR_HEIGHT + TAB_CONTENT_PADDING)
        );

        List<Type> types = new ArrayList<>(moduleCategories.keySet());
        float totalWidth = types.size() * 115f + (types.size() - 1) * CATEGORY_SPACING;
        float startX = (float) position.x + (CONTAINER_WIDTH - totalWidth) / 2;
        float y =(float) position.y + TAB_BAR_HEIGHT + TAB_CONTENT_PADDING;

        for (int i = 0; i < types.size(); i++) {
            Type type = types.get(i);
            float x = startX + i * (115f + CATEGORY_SPACING);

            moduleCategories.get(type).setPosition(new Vec2d(x, y));
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        render(context, mouseX, mouseY, delta, 1.0);
    }

    /**
     * Render container with optional animation
     */
    public void render(DrawContext context, int mouseX, int mouseY, float delta, double animProgress) {
        drag.updateDragging(this.position, mouseX, mouseY);
        long vg = NanoVGRenderer.getContext();

        tabSelector.render(context, mouseX, mouseY, delta, vg);

        switch (activeTabIndex) {
            case 0: // Modules tab
                renderModules(context, mouseX, mouseY, delta, vg, animProgress);
                break;
            case 1: // HUD tab
                elementCategory.render(context, mouseX, mouseY, delta, vg);
                break;
            case 2: // Themes tab
                themeSelector.render(context, mouseX, mouseY, delta, vg, animProgress);
                break;
            case 3: // HUD Editor tab
                hudEditorPanel.render(context, mouseX, mouseY, delta, vg);
                break;
        }
    }

    /**
     * Render the module categories
     */
    private void renderModules(DrawContext context, int mouseX, int mouseY, float delta, long vg, double animProgress) {
        updateHoveredModuleCategory(mouseX, mouseY);

        for (Map.Entry<Type, DropdownCategory> entry : moduleCategories.entrySet()) {
            DropdownCategory category = entry.getValue();
            float delay = category.getScaleDelay();

            double categoryProgress = calculateStaggeredProgress(animProgress, delay);
            float scale = (float) categoryProgress;

            Type type = entry.getKey();
            boolean isHovered = moduleCategories.get(type).isMouseOver(mouseX, mouseY);
            category.setHovered(isHovered);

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

    /**
     * Calculate animation progress with staggering effect
     */
    private double calculateStaggeredProgress(double masterProgress, float delay) {
        if (masterProgress <= delay) return 0;

        double frameProgress = (masterProgress - delay) / (1.0 - delay);
        return Math.min(1.0, frameProgress);
    }

    /**
     * Update which category is currently hovered
     */
    private void updateHoveredModuleCategory(int mouseX, int mouseY) {
        hoveredCategoryIndex = -1;

        int i = 0;
        for (Map.Entry<Type, DropdownCategory> entry : moduleCategories.entrySet()) {
            if (entry.getValue().isMouseOver(mouseX, mouseY)) {
                hoveredCategoryIndex = i;
                break;
            }
            i++;
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (tabSelector.mouseClicked(mouseX, mouseY, button)) {
            return;
        }

        switch (activeTabIndex) {
            case 0: // Modules
                handleModulesClick(mouseX, mouseY, button);
                break;
            case 1: // HUD
                elementCategory.mouseClicked(mouseX, mouseY, button);
                break;
            case 2: // Themes
                themeSelector.mouseClicked(mouseX, mouseY, button);
                break;
        }
    }

    /**
     * Handle clicks in module categories
     */
    private void handleModulesClick(double mouseX, double mouseY, int button) {
        for (DropdownCategory category : moduleCategories.values()) {
            if (category.isMouseOver(mouseX, mouseY)) {
                category.mouseClicked(mouseX, mouseY, button);
                return;
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        drag.dragging = false;

        switch (activeTabIndex) {
            case 0: // Modules
                for (DropdownCategory category : moduleCategories.values()) {
                    category.mouseReleased(mouseX, mouseY, button);
                }
                break;
            case 1: // HUD
                elementCategory.mouseReleased(mouseX, mouseY, button);
                break;
        }
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        switch (activeTabIndex) {
            case 0: // Modules
                for (DropdownCategory category : moduleCategories.values()) {
                    if (category.isMouseOver(mouseX, mouseY)) {
                        category.onScroll(mouseX, mouseY, horizontalAmount, verticalAmount);
                        return;
                    }
                }
                break;
            case 1: // HUD
                elementCategory.onScroll(mouseX, mouseY, horizontalAmount, verticalAmount);
                break;
            case 2: // Themes
                themeSelector.onScroll(mouseX, mouseY, horizontalAmount, verticalAmount);
                break;
        }
    }

    /**
     * Handle mouse drag events
     */
    public void mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (drag.dragging) {
            setPosition(new Vec2d(mouseX - drag.dragPositions.x, mouseY - drag.dragPositions.y));
            return;
        }

        switch (activeTabIndex) {
            case 0: // Modules
                for (DropdownCategory category : moduleCategories.values()) {
                    if (category.isMouseOver(mouseX, mouseY) && category.isExpanded()) {
                        category.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
                        return;
                    }
                }
                break;
            case 1: // HUD
                elementCategory.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
                break;
        }
    }

    /**
     * Handle character typing
     */
    public void onCharTyped(char chr, int modifiers) {
        switch (activeTabIndex) {
            case 0: // Modules
                for (DropdownCategory category : moduleCategories.values()) {
                    if (category.isExpanded()) {
                        category.onCharTyped(chr, modifiers);
                        return;
                    }
                }
                break;
            case 1: // HUD
                elementCategory.onCharTyped(chr, modifiers);
                break;
        }
    }

    /**
     * Handle key press events
     */
    public void onKeyPressed(int keyCode, int scanCode, int modifiers) {
        switch (activeTabIndex) {
            case 0: // Modules
                for (DropdownCategory category : moduleCategories.values()) {
                    if (category.isExpanded()) {
                        category.onKeyPressed(keyCode, scanCode, modifiers);
                        return;
                    }
                }
                break;
            case 1: // HUD
                elementCategory.onKeyPressed(keyCode, scanCode, modifiers);
                break;
        }
    }

    /**
     * Handle mouse movement for various interactions
     */
    public void mouseMoved(double mouseX, double mouseY) {
        switch (activeTabIndex) {
            case 0: // Modules
                for (DropdownCategory category : moduleCategories.values()) {
                    if (category.isMouseOver(mouseX, mouseY) && category.isExpanded()) {
                        category.mouseMoved(mouseX, mouseY);
                        return;
                    }
                }
                break;
            case 1: // HUD
                elementCategory.mouseMoved(mouseX, mouseY);
                break;
        }
    }

    /**
     * Set the container position and update all child components
     */
    public void setPosition(Vec2d position) {
        this.position = position;
        updatePositions();
    }

    /**
     * Get the container position
     */
    public Vec2d getPosition() {
        return position;
    }
}