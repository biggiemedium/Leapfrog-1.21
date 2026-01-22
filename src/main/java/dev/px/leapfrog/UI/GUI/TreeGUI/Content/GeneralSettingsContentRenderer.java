package dev.px.leapfrog.UI.GUI.TreeGUI.Content;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings.ModeSettingRenderer;
import dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings.NumberSettingRenderer;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.HUDEditorSettings;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Renderer for General Settings (Element Background configuration)
 */
public class GeneralSettingsContentRenderer extends ContentRenderer {

    // ===== CONSTANTS =====
    private static final double SECTION_SPACING = 12;
    private static final double SETTING_SPACING = 4;
    private static final double TREE_INDENT = 16;
    private static final double BUTTON_HEIGHT = 32;

    // ===== SETTING RENDERERS =====
    private final ModeSettingRenderer categoryRenderer = new ModeSettingRenderer();
    private final ModeSettingRenderer typeRenderer = new ModeSettingRenderer();
    private final NumberSettingRenderer numberRenderer = new NumberSettingRenderer();

    // ===== SETTINGS =====
    private final ModeSetting categorySetting;

    // Reference to the actual HUD editor settings
    private final HUDEditorSettings hudSettings;

    // ===== RENDERED ITEMS =====
    private final List<RenderedItem> renderedItems = new ArrayList<>();

    // ===== BUTTON STATE =====
    private RenderedButton editHudButton;

    // ===== CALLBACK =====
    private Runnable onEditHudClicked;

    public GeneralSettingsContentRenderer() {
        // Get the actual HUD editor settings from the element manager
        hudSettings = Leapfrog.ELEMENT.getHudEditorSettings();

        // Create pseudo-settings for the UI
        SettingHolder dummyHolder = new SettingHolder() {
        };

        // Category selector
        categorySetting = new ModeSetting("Category", dummyHolder)
                .add(new SubMode("Element Background"), new SubMode("Text Element Background"))
                .setDefault("Element Background");
    }

    /**
     * Set callback for when EDIT HUD button is clicked
     */
    public void setOnEditHudClicked(Runnable callback) {
        this.onEditHudClicked = callback;
    }

    // ===== MAIN RENDER METHOD =====
    @Override
    public void render(double x, double y, double width, double height, SettingHolder item) {
        render(x, y, width, height, item, 0, 0);
    }

    @Override
    public void render(double x, double y, double width, double height, SettingHolder item, double mouseX, double mouseY) {
        renderedItems.clear();
        editHudButton = null;
        double currentY = y + PADDING + 8 - scrollOffset;
        double startY = currentY;

        // Calculate total content height for tree line
        double totalContentHeight = calculateTotalHeight();

        // Render title section
        currentY = renderTitleSection(x, currentY, totalContentHeight);

        // Render settings with tree structure
        double contentX = x + PADDING + 20;
        double contentWidth = width - PADDING * 2 - 30;
        double treeLineX = x + TREE_LINE_OFFSET;

        currentY = renderSettingsTree(contentX, currentY, contentWidth, treeLineX, mouseX, mouseY);

        // Add spacing before HUD Editor section
        currentY += SECTION_SPACING;

        // Render HUD Editor section
        currentY = renderHudEditorSection(x, currentY, contentWidth, treeLineX, mouseX, mouseY);

        maxScroll = Math.max(0, (currentY - startY) - height + PADDING * 2);
    }

    // ===== SECTION RENDERERS =====

    private double renderTitleSection(double x, double currentY, double treeLineHeight) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double accentBarX = x + ACCENT_BAR_OFFSET;
        double titleTextX = x + PADDING + TITLE_TEXT_OFFSET;

        // Vertical bar
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY,
                (float) accentBarX, (float) (currentY + treeLineHeight), TREE_LINE_COLOR, 1.5f);

        // Title
        Leapfrog.NANOVG.drawText("General Settings", (float) titleTextX, (float) (currentY + 8), 16, accentMain);
        currentY += 20;

        // Underline
        double underlineEndX = titleTextX + getTextWidth("General Settings", 16) + 40;
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY, (float) underlineEndX, (float) currentY, TREE_LINE_COLOR, 1.5f);
        currentY += 20;

        return currentY;
    }

    private double renderSettingsTree(double x, double y, double width, double treeLineX, double mouseX, double mouseY) {
        double currentY = y;
        int itemIndex = 0;
        int totalItems = calculateTotalItems();

        // Category selector
        final double categoryY = currentY;
        currentY = renderTreeItem(x, currentY, width, treeLineX, itemIndex++, totalItems, () -> {
            double height = categoryRenderer.render(x, categoryY, width, categorySetting, mouseX, mouseY);
            renderedItems.add(new RenderedItem(categorySetting, x, categoryY, width, height, RenderedType.CATEGORY));
            return height;
        });

        // Get the actual settings based on category
        ModeSetting actualTypeSetting = getCurrentTypeSetting();
        NumberSetting actualAlphaSetting = getCurrentAlphaSetting();
        NumberSetting actualRadiusSetting = getCurrentRadiusSetting();
        NumberSetting actualBlurSetting = getCurrentBlurSetting();
        NumberSetting actualOutlineSetting = getCurrentOutlineSetting();

        // Background type
        final double typeY = currentY;
        currentY = renderTreeItem(x, currentY, width, treeLineX, itemIndex++, totalItems, () -> {
            double height = typeRenderer.render(x, typeY, width, actualTypeSetting, mouseX, mouseY);
            renderedItems.add(new RenderedItem(actualTypeSetting, x, typeY, width, height, RenderedType.TYPE));
            return height;
        });

        Element.BackgroundType type = getBackgroundTypeFromSetting();

        if (type != Element.BackgroundType.NONE) {
            // Alpha slider (indented)
            final double alphaY = currentY;
            currentY = renderTreeItem(x + TREE_INDENT, currentY, width - TREE_INDENT, treeLineX, itemIndex++, totalItems, () -> {
                double height = numberRenderer.render(x + TREE_INDENT, alphaY, width - TREE_INDENT, actualAlphaSetting, mouseX, mouseY);
                renderedItems.add(new RenderedItem(actualAlphaSetting, x + TREE_INDENT, alphaY, width - TREE_INDENT, height, RenderedType.ALPHA));
                return height;
            });

            // Radius slider (indented)
            final double radiusY = currentY;
            currentY = renderTreeItem(x + TREE_INDENT, currentY, width - TREE_INDENT, treeLineX, itemIndex++, totalItems, () -> {
                double height = numberRenderer.render(x + TREE_INDENT, radiusY, width - TREE_INDENT, actualRadiusSetting, mouseX, mouseY);
                renderedItems.add(new RenderedItem(actualRadiusSetting, x + TREE_INDENT, radiusY, width - TREE_INDENT, height, RenderedType.RADIUS));
                return height;
            });

            // Type-specific sliders
            if (type == Element.BackgroundType.BLURRY || type == Element.BackgroundType.GLASS) {
                final double blurY = currentY;
                currentY = renderTreeItem(x + TREE_INDENT, currentY, width - TREE_INDENT, treeLineX, itemIndex++, totalItems, () -> {
                    double height = numberRenderer.render(x + TREE_INDENT, blurY, width - TREE_INDENT, actualBlurSetting, mouseX, mouseY);
                    renderedItems.add(new RenderedItem(actualBlurSetting, x + TREE_INDENT, blurY, width - TREE_INDENT, height, RenderedType.BLUR));
                    return height;
                });
            }

            if (type == Element.BackgroundType.OUTLINED) {
                final double outlineY = currentY;
                currentY = renderTreeItem(x + TREE_INDENT, currentY, width - TREE_INDENT, treeLineX, itemIndex++, totalItems, () -> {
                    double height = numberRenderer.render(x + TREE_INDENT, outlineY, width - TREE_INDENT, actualOutlineSetting, mouseX, mouseY);
                    renderedItems.add(new RenderedItem(actualOutlineSetting, x + TREE_INDENT, outlineY, width - TREE_INDENT, height, RenderedType.OUTLINE));
                    return height;
                });
            }
        }

        return currentY;
    }

    private double renderHudEditorSection(double x, double currentY, double contentWidth, double treeLineX, double mouseX, double mouseY) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double accentBarX = x + ACCENT_BAR_OFFSET;
        double titleTextX = x + PADDING + TITLE_TEXT_OFFSET;

        // Calculate total height for tree line (section title + underline + button)
        double sectionHeight = 14 + 10 + BUTTON_HEIGHT;

        // Vertical bar
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY,
                (float) accentBarX, (float) (currentY + sectionHeight), TREE_LINE_COLOR, 1.5f);

        // Section title
        Leapfrog.NANOVG.drawText("HUD Editor", (float) titleTextX, (float) (currentY + 6), 11, accentMain);
        currentY += 14;

        // Underline
        double underlineEndX = titleTextX + getTextWidth("HUD Editor", 11) + 30;
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY, (float) underlineEndX, (float) currentY, TREE_LINE_COLOR, 1.5f);
        currentY += 10;

        // Render the button with tree connection
        double buttonX = x + PADDING + 20;
        double buttonWidth = contentWidth - PADDING * 2 - 30;
        currentY = renderEditHudButton(buttonX, currentY, buttonWidth, treeLineX, mouseX, mouseY);

        return currentY;
    }

    private double renderEditHudButton(double x, double y, double width, double treeLineX, double mouseX, double mouseY) {
        // Tree structure
        double buttonCenterY = y + BUTTON_HEIGHT / 2;

        // Vertical line to button (last item in section)
        Leapfrog.NANOVG.drawLine((float) treeLineX, (float) (y - 10),
                (float) treeLineX, (float) buttonCenterY, TREE_LINE_COLOR, 1.0f);

        // Horizontal connector
        Leapfrog.NANOVG.drawLine((float) treeLineX, (float) buttonCenterY,
                (float) (treeLineX + 8), (float) buttonCenterY, TREE_LINE_COLOR, 1.0f);

        // Check hover state
        boolean isHovering = mouseX >= x && mouseX <= x + width &&
                mouseY >= y && mouseY <= y + BUTTON_HEIGHT;

        // Button background - softer red/orange
        Color buttonColor = isHovering
                ? new Color(180, 70, 60, 255)  // Lighter on hover
                : new Color(160, 60, 50, 255); // Muted red-orange

        Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) BUTTON_HEIGHT, 3, buttonColor);

        // Button border
        Color borderColor = new Color(200, 90, 80, 180);
        Leapfrog.NANOVG.drawRoundedRectOutline((float) x, (float) y, (float) width, (float) BUTTON_HEIGHT, 3, borderColor, 1.0f);

        // Button text - centered
        String buttonText = "EDIT HUD";
        float textWidth = getTextWidth(buttonText, 10);
        float textX = (float) (x + (width - textWidth) / 2);
        float textY = (float) (y + BUTTON_HEIGHT / 2 + 4);
        Leapfrog.NANOVG.drawText(buttonText, textX, textY, 10, Color.WHITE);

        // Store button bounds for click detection
        editHudButton = new RenderedButton(x, y, width, BUTTON_HEIGHT);

        return y + BUTTON_HEIGHT + 6; // Small spacing after button
    }

    private double renderTreeItem(double x, double y, double width, double treeLineX, int index, int total, java.util.function.Supplier<Double> renderer) {
        double startY = y;
        boolean isLast = (index == total - 1);

        // Render the actual item
        double height = renderer.get();
        double centerY = startY + height / 2;

        // Draw tree lines
        if (!isLast) {
            // Vertical line continues
            Leapfrog.NANOVG.drawLine((float) treeLineX, (float) startY,
                    (float) treeLineX, (float) (startY + height + SETTING_SPACING), TREE_LINE_COLOR, 1.0f);
        } else {
            // Last item - only draw to center
            Leapfrog.NANOVG.drawLine((float) treeLineX, (float) startY,
                    (float) treeLineX, (float) centerY, TREE_LINE_COLOR, 1.0f);
        }

        // Horizontal connector
        Leapfrog.NANOVG.drawLine((float) treeLineX, (float) centerY,
                (float) (treeLineX + 8), (float) centerY, TREE_LINE_COLOR, 1.0f);

        return startY + height + SETTING_SPACING;
    }

    // ===== HELPER METHODS TO GET ACTUAL SETTINGS =====

    private ModeSetting getCurrentTypeSetting() {
        return isTextElementCategory() ? hudSettings.textBackgroundType : hudSettings.elementBackgroundType;
    }

    private NumberSetting getCurrentAlphaSetting() {
        return isTextElementCategory() ? hudSettings.textBackgroundAlpha : hudSettings.elementBackgroundAlpha;
    }

    private NumberSetting getCurrentRadiusSetting() {
        return isTextElementCategory() ? hudSettings.textBackgroundRadius : hudSettings.elementBackgroundRadius;
    }

    private NumberSetting getCurrentBlurSetting() {
        return isTextElementCategory() ? hudSettings.textBlurStrength : hudSettings.elementBlurStrength;
    }

    private NumberSetting getCurrentOutlineSetting() {
        return isTextElementCategory() ? hudSettings.textOutlineWidth : hudSettings.elementOutlineWidth;
    }

    // ===== EVENT HANDLERS =====

    public boolean handleClick(double mouseX, double mouseY, int button) {
        if (button != 0) return false;

        // Check if EDIT HUD button was clicked
        if (editHudButton != null && editHudButton.contains(mouseX, mouseY)) {
            if (onEditHudClicked != null) {
                onEditHudClicked.run();
            }
            return true;
        }

        for (RenderedItem item : renderedItems) {
            if (!item.contains(mouseX, mouseY)) continue;

            boolean handled = false;

            switch (item.type) {
                case CATEGORY:
                    handled = categoryRenderer.mouseClicked(item.x, item.y, item.width, categorySetting, mouseX, mouseY, button);
                    break;

                case TYPE:
                case ALPHA:
                case RADIUS:
                case BLUR:
                case OUTLINE:
                    // Get the actual setting object from the rendered item
                    if (item.setting instanceof ModeSetting) {
                        handled = typeRenderer.mouseClicked(item.x, item.y, item.width, (ModeSetting) item.setting, mouseX, mouseY, button);
                    } else if (item.setting instanceof NumberSetting) {
                        handled = numberRenderer.mouseClicked(item.x, item.y, item.width, (NumberSetting) item.setting, mouseX, mouseY, button);
                    }
                    break;
            }

            if (handled) {
                applySettingsToBackgroundManager();
                return true;
            }
        }

        return false;
    }

    public boolean handleMouseDragged(double mouseX, double mouseY) {
        boolean updated = false;

        for (RenderedItem item : renderedItems) {
            if (item.setting instanceof NumberSetting) {
                if (numberRenderer.mouseDragged(item.x, item.y, item.width, (NumberSetting) item.setting, mouseX, mouseY)) {
                    updated = true;
                }
            }
        }

        if (updated) {
            applySettingsToBackgroundManager();
        }

        return updated;
    }

    public boolean handleMouseReleased(double mouseX, double mouseY, int button) {
        if (button != 0) return false;

        boolean handled = false;

        for (RenderedItem item : renderedItems) {
            if (item.setting instanceof NumberSetting) {
                if (numberRenderer.mouseReleased(item.x, item.y, item.width, (NumberSetting) item.setting, mouseX, mouseY, button)) {
                    handled = true;
                }
            }
        }

        return handled;
    }

    // ===== UTILITY METHODS =====

    private void applySettingsToBackgroundManager() {
        Element.BackgroundType type = getBackgroundTypeFromSetting();

        Element.BackgroundSettings settings = new Element.BackgroundSettings(
                type != Element.BackgroundType.NONE, // enabled if not NONE
                type,
                getCurrentAlphaSetting().getValue().floatValue(),
                getCurrentRadiusSetting().getValue().floatValue(),
                getCurrentBlurSetting().getValue().floatValue(),
                getCurrentOutlineSetting().getValue().floatValue()
        );

        if (isTextElementCategory()) {
            Element.BackgroundManager.setTextBackgroundSettings(settings);
        } else {
            Element.BackgroundManager.setElementBackgroundSettings(settings);
        }

        // Update the global settings immediately
        hudSettings.updateGlobalSettings();
    }

    private boolean isTextElementCategory() {
        return categorySetting.getValue().getName().equals("Text Element Background");
    }

    private Element.BackgroundType getBackgroundTypeFromSetting() {
        ModeSetting typeSetting = getCurrentTypeSetting();
        String name = typeSetting.getValue().getName();
        return switch (name) {
            case "HUD Shader" -> Element.BackgroundType.HUD_SHADER;
            case "Glass" -> Element.BackgroundType.GLASS;
            case "Blurry" -> Element.BackgroundType.BLURRY;
            case "Outlined" -> Element.BackgroundType.OUTLINED;
            case "None" -> Element.BackgroundType.NONE;
            default -> Element.BackgroundType.NONE;
        };
    }

    private int calculateTotalItems() {
        int count = 1; // Category

        count++; // Type

        Element.BackgroundType type = getBackgroundTypeFromSetting();
        if (type != Element.BackgroundType.NONE) {
            count += 2; // Alpha + Radius

            if (type == Element.BackgroundType.BLURRY || type == Element.BackgroundType.GLASS) {
                count++; // Blur
            }
            if (type == Element.BackgroundType.OUTLINED) {
                count++; // Outline
            }
        }

        return count;
    }

    private double calculateTotalHeight() {
        double height = 80; // Title + spacing
        height += 30; // Category

        height += 30; // Type dropdown

        Element.BackgroundType type = getBackgroundTypeFromSetting();
        if (type != Element.BackgroundType.NONE) {
            height += 70; // Alpha + Radius

            if (type == Element.BackgroundType.BLURRY || type == Element.BackgroundType.GLASS) {
                height += 32; // Blur slider
            }
            if (type == Element.BackgroundType.OUTLINED) {
                height += 32; // Outline slider
            }
        }

        // Add HUD Editor section
        height += SECTION_SPACING; // Spacing before section
        height += 14; // Section title
        height += 10; // Underline spacing
        height += BUTTON_HEIGHT; // Button
        height += 6; // Spacing after button

        return height;
    }

    @Override
    protected String getItemName(SettingHolder item) {
        return "General Settings";
    }

    @Override
    protected double calculateTreeLineHeight(SettingHolder item) {
        return calculateTotalHeight();
    }

    @Override
    protected void renderMetadata(double x, double currentY, double lineX, SettingHolder item) {
        // No metadata for general settings
    }

    // ===== HELPER CLASSES =====

    private enum RenderedType {
        CATEGORY, TYPE, ALPHA, RADIUS, BLUR, OUTLINE
    }

    private static class RenderedItem {
        Object setting;
        double x, y, width, height;
        RenderedType type;

        RenderedItem(Object setting, double x, double y, double width, double height, RenderedType type) {
            this.setting = setting;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.type = type;
        }

        boolean contains(double mx, double my) {
            return mx >= x && mx <= x + width && my >= y && my <= y + height;
        }
    }

    private static class RenderedButton {
        double x, y, width, height;

        RenderedButton(double x, double y, double width, double height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        boolean contains(double mx, double my) {
            return mx >= x && mx <= x + width && my >= y && my <= y + height;
        }
    }
}