package dev.px.leapfrog.UI.GUI.TreeGUI.Category;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import org.lwjgl.nanovg.NanoVG;

import java.awt.Color;
import java.util.*;

/**
 * Renderer for Element category tree
 * Features:
 * - General Settings
 * - Text Elements (expandable subcategory)
 * - Elements (expandable subcategory)
 */
public class ElementCategoryRenderer extends TreeCategoryRenderer {

    // Tree expansion state
    private boolean generalSettingsExpanded = false;
    private boolean textElementsExpanded = false;
    private boolean elementsExpanded = false;

    // Animations
    private Animation generalSettingsAnimation = new Animation(250f, false, Easing.CUBIC_OUT);
    private Animation textElementsAnimation = new Animation(250f, false, Easing.CUBIC_OUT);
    private Animation elementsAnimation = new Animation(250f, false, Easing.CUBIC_OUT);

    // Highlight animations
    private Animation generalSettingsHighlight = new Animation(300f, false, Easing.CUBIC_OUT);
    private Animation textElementsHighlight = new Animation(300f, false, Easing.CUBIC_OUT);
    private Animation elementsHighlight = new Animation(300f, false, Easing.CUBIC_OUT);
    private Map<String, Animation> elementHighlightAnimations = new HashMap<>();

    // Special item for General Settings
    private final GeneralSettingsItem generalSettingsItem = new GeneralSettingsItem();

    public ElementCategoryRenderer() {
        // Initialize highlight animations for all elements
        for (Element element : Leapfrog.ELEMENT.getAllElements()) {
            elementHighlightAnimations.put(element.getName(), new Animation(300f, false, Easing.CUBIC_OUT));
        }
    }

    @Override
    public void updateHighlightAnimations() {
        if (selectedItem == generalSettingsItem) {
            // General Settings is selected
            generalSettingsHighlight.setState(generalSettingsExpanded);
            textElementsHighlight.setState(false);
            elementsHighlight.setState(false);

            // Fade out all element highlights
            for (Animation anim : elementHighlightAnimations.values()) {
                anim.setState(false);
            }
        } else if (selectedItem instanceof Element) {
            // An element is selected
            Element selectedElement = (Element) selectedItem;
            String selectedName = selectedElement.getName();
            boolean isTextElement = selectedElement instanceof TextElement;

            generalSettingsHighlight.setState(false);
            textElementsHighlight.setState(isTextElement && textElementsExpanded);
            elementsHighlight.setState(!isTextElement && elementsExpanded);

            // Update element highlights
            for (String elementName : elementHighlightAnimations.keySet()) {
                Animation highlightAnim = elementHighlightAnimations.get(elementName);
                highlightAnim.setState(elementName.equals(selectedName));
            }
        } else {
            // Nothing selected - fade out all highlights
            generalSettingsHighlight.setState(false);
            textElementsHighlight.setState(false);
            elementsHighlight.setState(false);
            for (Animation anim : elementHighlightAnimations.values()) {
                anim.setState(false);
            }
        }
    }

    @Override
    public double renderTree(double x, double currentY, double width, double clipTop, double clipBottom,
                             double mouseX, double mouseY) {

        // 1. Render "General Settings" section
        if (isVisible(currentY, clipTop, clipBottom)) {
            renderTypeNode(x + PADDING, currentY, width - PADDING * 2, "General Settings",
                    generalSettingsExpanded, isMouseOverRow(mouseX, mouseY, x, currentY, width),
                    generalSettingsHighlight.getAnimationFactor());
        }
        currentY += ROW_HEIGHT;

        // Render General Settings content (expandable)
        double generalExpansionFactor = generalSettingsAnimation.getAnimationFactor();
        if (generalExpansionFactor > 0.01) {
            double rowHeight = ROW_HEIGHT * generalExpansionFactor;
            if (isVisible(currentY, clipTop, clipBottom) && rowHeight > 1) {
                renderNode(x + PADDING, currentY, width - PADDING * 2, "Element Background", 1, false,
                        isMouseOverRow(mouseX, mouseY, x, currentY, width), false, generalSettingsItem,
                        true, generalExpansionFactor, generalSettingsHighlight.getAnimationFactor());
            }
            currentY += rowHeight;
        }

        // 2. Render "Text Elements" section
        List<Element> textElements = getTextElements();

        if (isVisible(currentY, clipTop, clipBottom)) {
            renderTypeNode(x + PADDING, currentY, width - PADDING * 2, "Text Elements",
                    textElementsExpanded, isMouseOverRow(mouseX, mouseY, x, currentY, width),
                    textElementsHighlight.getAnimationFactor());
        }
        currentY += ROW_HEIGHT;

        // Render Text Elements list (expandable)
        double textElementsExpansionFactor = textElementsAnimation.getAnimationFactor();
        if (textElementsExpansionFactor > 0.01) {
            for (int i = 0; i < textElements.size(); i++) {
                Element element = textElements.get(i);
                Animation highlightAnim = elementHighlightAnimations.get(element.getName());
                boolean isLast = (i == textElements.size() - 1);

                double elementRowHeight = ROW_HEIGHT * textElementsExpansionFactor;
                if (isVisible(currentY, clipTop, clipBottom) && elementRowHeight > 1) {
                    renderNode(x + PADDING, currentY, width - PADDING * 2, element.getName(), 1, false,
                            isMouseOverRow(mouseX, mouseY, x, currentY, width), false, element,
                            isLast, textElementsExpansionFactor, highlightAnim.getAnimationFactor());
                }
                currentY += elementRowHeight;
            }
        }

        // 3. Render "Elements" section
        List<Element> regularElements = getRegularElements();

        if (isVisible(currentY, clipTop, clipBottom)) {
            renderTypeNode(x + PADDING, currentY, width - PADDING * 2, "Elements",
                    elementsExpanded, isMouseOverRow(mouseX, mouseY, x, currentY, width),
                    elementsHighlight.getAnimationFactor());
        }
        currentY += ROW_HEIGHT;

        // Render Elements list (expandable)
        double elementsExpansionFactor = elementsAnimation.getAnimationFactor();
        if (elementsExpansionFactor > 0.01) {
            for (int i = 0; i < regularElements.size(); i++) {
                Element element = regularElements.get(i);
                Animation highlightAnim = elementHighlightAnimations.get(element.getName());
                boolean isLast = (i == regularElements.size() - 1);

                double elementRowHeight = ROW_HEIGHT * elementsExpansionFactor;
                if (isVisible(currentY, clipTop, clipBottom) && elementRowHeight > 1) {
                    renderNode(x + PADDING, currentY, width - PADDING * 2, element.getName(), 1, false,
                            isMouseOverRow(mouseX, mouseY, x, currentY, width), false, element,
                            isLast, elementsExpansionFactor, highlightAnim.getAnimationFactor());
                }
                currentY += elementRowHeight;
            }
        }

        return currentY;
    }

    /**
     * Render a Type node (category header)
     */
    private void renderTypeNode(double x, double y, double width, String label, boolean expanded,
                                boolean hovered, double highlightFactor) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();

        // Background
        if (hovered) {
            Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) ROW_HEIGHT, 3, ROW_HOVER);
        }

        double currentX = x;

        Color iconColor = highlightFactor > 0.01 ?
                blendColors(TEXT_DIM, accentMain, highlightFactor * 0.5) : TEXT_DIM;
        iconColor = hovered ? accentMain : iconColor;

        // Expand arrow - use dropdown. png
        int dropdownIcon = loadIcon("dropdown");
        if (dropdownIcon != 0) {
            Leapfrog.NANOVG.saveState();
            float iconX = (float) currentX;
            float iconY = (float) (y + ROW_HEIGHT / 2 - DROPDOWN_SIZE / 2);

            if (!expanded) {
                // Rotate 90 degrees right when collapsed
                Leapfrog.NANOVG.translate(iconX + DROPDOWN_SIZE / 2, iconY + DROPDOWN_SIZE / 2);
                Leapfrog.NANOVG.rotate((float) Math.toRadians(-90));
                drawIcon(dropdownIcon, -DROPDOWN_SIZE / 2, -DROPDOWN_SIZE / 2, DROPDOWN_SIZE, iconColor);
            } else {
                // Down (V) when expanded
                drawIcon(dropdownIcon, iconX, iconY, DROPDOWN_SIZE, iconColor);
            }

            Leapfrog.NANOVG.restoreState();
        } else {
            // Fallback to text icon
            Leapfrog.NANOVG.drawCenteredText(expanded ? "▾" : "▸", (float) currentX, (float) (y + ROW_HEIGHT / 2), 9, iconColor);
        }
        currentX += DROPDOWN_SIZE + 10;

        Color textColor = hovered ? TEXT_COLOR : TEXT_DIM;
        long vg = Leapfrog.NANOVG.getContext();
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);
        Leapfrog.NANOVG.drawText(label, (float) currentX, (float) (y + ROW_HEIGHT / 2), 11, textColor);
    }

    @Override
    public boolean handleTreeClick(double mouseX, double mouseY, double x, double currentY,
                                   double width, int button) {

        // 1. Check "General Settings" header click
        if (isMouseOverRow(mouseX, mouseY, x, currentY, width)) {
            if (button == 0) toggleGeneralSettings();
            return true;
        }
        currentY += ROW_HEIGHT;

        // Check General Settings item click
        if (generalSettingsAnimation.getAnimationFactor() > 0.01) {
            double rowHeight = ROW_HEIGHT * generalSettingsAnimation.getAnimationFactor();
            if (isMouseOverRow(mouseX, mouseY, x, currentY, width) && rowHeight > ROW_HEIGHT * 0.5) {
                if (button == 0) {
                    selectedItem = generalSettingsItem;
                    if (contentPanel != null) {
                        contentPanel.resetScroll();
                    }
                }
                return true;
            }
            currentY += rowHeight;
        }

        // 2. Check "Text Elements" header click
        if (isMouseOverRow(mouseX, mouseY, x, currentY, width)) {
            if (button == 0) toggleTextElements();
            return true;
        }
        currentY += ROW_HEIGHT;

        // Check individual text element clicks
        if (textElementsAnimation.getAnimationFactor() > 0.01) {
            List<Element> textElements = getTextElements();
            double expansionFactor = textElementsAnimation.getAnimationFactor();

            for (Element element : textElements) {
                double elementRowHeight = ROW_HEIGHT * expansionFactor;
                if (isMouseOverRow(mouseX, mouseY, x, currentY, width) && elementRowHeight > ROW_HEIGHT * 0.5) {
                    if (button == 1) {
                        // Right click - toggle element
                        element.toggle();
                    } else if (button == 0) {
                        // Left click - select element
                        selectedItem = element;
                        if (contentPanel != null) {
                            contentPanel.resetScroll();
                        }
                    }
                    return true;
                }
                currentY += elementRowHeight;
            }
        }

        // 3. Check "Elements" header click
        if (isMouseOverRow(mouseX, mouseY, x, currentY, width)) {
            if (button == 0) toggleElements();
            return true;
        }
        currentY += ROW_HEIGHT;

        // Check individual element clicks
        if (elementsAnimation.getAnimationFactor() > 0.01) {
            List<Element> regularElements = getRegularElements();
            double expansionFactor = elementsAnimation.getAnimationFactor();

            for (Element element : regularElements) {
                double elementRowHeight = ROW_HEIGHT * expansionFactor;
                if (isMouseOverRow(mouseX, mouseY, x, currentY, width) && elementRowHeight > ROW_HEIGHT * 0.5) {
                    if (button == 1) {
                        // Right click - toggle element
                        element.toggle();
                    } else if (button == 0) {
                        // Left click - select element
                        selectedItem = element;
                        if (contentPanel != null) {
                            contentPanel.resetScroll();
                        }
                    }
                    return true;
                }
                currentY += elementRowHeight;
            }
        }

        return false;
    }

    private void toggleGeneralSettings() {
        generalSettingsExpanded = !generalSettingsExpanded;
        generalSettingsAnimation.setState(generalSettingsExpanded);
    }

    private void toggleTextElements() {
        textElementsExpanded = !textElementsExpanded;
        textElementsAnimation.setState(textElementsExpanded);
    }

    private void toggleElements() {
        elementsExpanded = !elementsExpanded;
        elementsAnimation.setState(elementsExpanded);
    }

    /**
     * Get all TextElements sorted alphabetically by name
     */
    private List<Element> getTextElements() {
        List<Element> textElements = new ArrayList<>();
        for (Element element : Leapfrog.ELEMENT.getAllElements()) {
            if (element instanceof TextElement) {
                textElements.add(element);
            }
        }
        textElements.sort(Comparator.comparing(Element::getName));
        return textElements;
    }

    /**
     * Get all non-TextElements sorted alphabetically by name
     */
    private List<Element> getRegularElements() {
        List<Element> regularElements = new ArrayList<>();
        for (Element element : Leapfrog.ELEMENT.getAllElements()) {
            if (!(element instanceof TextElement)) {
                regularElements.add(element);
            }
        }
        regularElements.sort(Comparator.comparing(Element::getName));
        return regularElements;
    }

    public static class GeneralSettingsItem extends SettingHolder {
        public GeneralSettingsItem() {
            super();
            this.toggled = true; // Always "enabled"
        }

        public String getName() {
            return "Element Background";
        }

        public String getDescription() {
            return "Configure global element background settings";
        }
    }
}