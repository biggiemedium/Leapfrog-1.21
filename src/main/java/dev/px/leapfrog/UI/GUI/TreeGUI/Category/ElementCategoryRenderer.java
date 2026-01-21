package dev. px.leapfrog.UI.GUI.TreeGUI.Category;

import dev.px.leapfrog.Setting.SettingHolder;

import java.util.ArrayList;
import java.util.List;

/**
 * Renderer for Element category tree
 */
public class ElementCategoryRenderer extends TreeCategoryRenderer {

    @Override
    public void updateHighlightAnimations() {
        // Elements don't have hierarchical highlighting
    }

    @Override
    public double renderTree(double x, double currentY, double width, double clipTop, double clipBottom,
                             double mouseX, double mouseY) {
        List<SettingHolder> elements = getElements();

        for (int i = 0; i < elements.size(); i++) {
            SettingHolder element = elements. get(i);
            if (isVisible(currentY, clipTop, clipBottom)) {
                renderNode(x + PADDING, currentY, width - PADDING * 2, element.getClass().getSimpleName(), 0, false,
                        isMouseOverRow(mouseX, mouseY, x, currentY, width), false, element, i == elements.size() - 1, 1.0, 0.0);
            }
            currentY += ROW_HEIGHT;
        }
        return currentY;
    }

    @Override
    public boolean handleTreeClick(double mouseX, double mouseY, double x, double currentY, double width, int button) {
        List<SettingHolder> elements = getElements();

        for (SettingHolder element : elements) {
            if (isMouseOverRow(mouseX, mouseY, x, currentY, width)) {
                if (button == 0) {
                    element.toggle();
                } else if (button == 1) {
                    selectedItem = element;
                    if (contentPanel != null) {
                        contentPanel.resetScroll();
                    }
                }
                return true;
            }
            currentY += ROW_HEIGHT;
        }
        return false;
    }

    private List<SettingHolder> getElements() {
        // TODO: Replace with actual element manager
        return new ArrayList<>();
    }
}