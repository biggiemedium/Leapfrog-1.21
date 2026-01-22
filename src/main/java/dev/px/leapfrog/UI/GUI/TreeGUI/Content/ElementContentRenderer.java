package dev.px.leapfrog.UI.GUI.TreeGUI.Content;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Setting.SettingGroup;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings.*;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.util.Identifier;
import org.lwjgl.nanovg.NanoVG;

import java.awt.Color;
import java.util.*;

public class ElementContentRenderer extends ContentRenderer {

    // Shared setting renderers (same as ModuleContentRenderer)
    private final BooleanSettingRenderer booleanRenderer = new BooleanSettingRenderer();
    private final BindSettingRenderer bindRenderer = new BindSettingRenderer();
    private final NumberSettingRenderer numberRenderer = new NumberSettingRenderer();
    private final ModeSettingRenderer modeRenderer = new ModeSettingRenderer();
    private final StringSettingRenderer stringRenderer = new StringSettingRenderer();
    private final ColorPickerSettingRenderer colorPickerRenderer = new ColorPickerSettingRenderer();
    private final BoundNumberSettingRenderer boundNumberRenderer = new BoundNumberSettingRenderer();

    private Element currentElement;

    // Grid & group settings
    private static final int GRID_COLUMNS = 2;
    private static final double GRID_GAP = 16;
    private static final double SETTING_HEIGHT = 24;
    private static final int DROPDOWN_SIZE = 8;

    private final List<RenderedItem> renderedItems = new ArrayList<>();
    private final Map<SettingGroup, Boolean> groupExpanded = new HashMap<>();
    private final Map<SettingGroup, Animation> groupAnimations = new HashMap<>();

    // Dropdown icon cache
    private static Integer dropdownIconHandle = null;

    @Override
    public void render(double x, double y, double width, double height, SettingHolder item) {
        render(x, y, width, height, item, 0, 0);
    }

    @Override
    public void render(double x, double y, double width, double height, SettingHolder item, double mouseX, double mouseY) {
        if (!(item instanceof Element)) return;

        Element element = (Element) item;
        this.currentElement = element;
        renderedItems.clear();

        double currentY = y + PADDING + 8 - scrollOffset;
        double startY = currentY;

        // Element info section
        double elementTreeLineHeight = calculateElementInfoTreeLineHeight(element);
        currentY = renderElementInfoSection(x, currentY, element, elementTreeLineHeight);

        // Client settings section
        if (!element.getSettings().isEmpty()) {
            currentY += 16;
            currentY = renderClientSettingsSection(x, currentY, width, element, mouseX, mouseY);
        }

        maxScroll = Math.max(0, currentY - startY - height + PADDING * 2);
    }

    private double renderElementInfoSection(double x, double currentY, Element element, double treeLineHeight) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double accentBarX = x + ACCENT_BAR_OFFSET;
        double titleTextX = x + PADDING + TITLE_TEXT_OFFSET;

        // Vertical bar
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY,
                (float) accentBarX, (float) (currentY + treeLineHeight), TREE_LINE_COLOR, 1.5f);

        // Title
        Leapfrog.NANOVG.drawText(element.getName(), (float) titleTextX, (float) (currentY + 8), 16, accentMain);
        currentY += 20;

        // Underline
        double underlineEndX = titleTextX + getTextWidth(element.getName(), 16) + 40;
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY, (float) underlineEndX, (float) currentY, TREE_LINE_COLOR, 1.5f);
        currentY += 8;

        // Metadata
        renderMetadata(x, currentY, x + TREE_LINE_OFFSET, element);
        return currentY + getMetadataRowCount(element) * 22;
    }

    private double renderClientSettingsSection(double x, double currentY, double contentWidth, Element element,
                                               double mouseX, double mouseY) {
        List<Setting<?>> elementSettings = new ArrayList<>();

        // Get all settings
        for (Setting<?> setting : element.getSettings()) {
            elementSettings.add(setting);

            // If it's a ModeSetting, add its sub-values (mode settings) RIGHT AFTER
            if (setting instanceof ModeSetting) {
                ModeSetting modeSetting = (ModeSetting) setting;
                List<Setting<?>> subValues = modeSetting.getSubValues();
                if (subValues != null && !subValues.isEmpty()) {
                    elementSettings.addAll(subValues);
                }
            }
        }

        if (elementSettings.isEmpty()) return currentY;

        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double accentBarX = x + ACCENT_BAR_OFFSET;
        double titleTextX = x + PADDING + TITLE_TEXT_OFFSET;
        double sectionStartY = currentY;

        // Title
        Leapfrog.NANOVG.drawText("Client Settings", (float) titleTextX, (float) (currentY + 8), 13, accentMain);
        currentY += 18;

        // Underline
        double underlineEndX = titleTextX + getTextWidth("Client Settings", 13) + 40;
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY, (float) underlineEndX, (float) currentY, TREE_LINE_COLOR, 1.5f);
        currentY += 12;

        // Render settings grid
        double settingsX = x + PADDING + 20;
        double settingsWidth = contentWidth - PADDING * 2 - 30;

        currentY = renderSettingsGrid(settingsX, currentY, settingsWidth, elementSettings, mouseX, mouseY);

        // Draw vertical tree line for entire section
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) sectionStartY,
                (float) accentBarX, (float) currentY, TREE_LINE_COLOR, 1.5f);

        return currentY;
    }

    private double renderSettingsGrid(double x, double y, double width, List<Setting<?>> settings,
                                      double mouseX, double mouseY) {
        double currentY = y;
        double columnWidth = (width - GRID_GAP) / GRID_COLUMNS;
        int column = 0;
        double rowStartY = currentY;
        double maxRowHeight = 0;

        // Track the last ModeSetting we encountered
        ModeSetting lastModeSetting = null;
        double modeSettingRowY = 0;
        int modeSubSettingIndex = 0;
        int totalVisibleModeSubSettings = 0;

        // Filter visible settings first
        List<Setting<?>> visibleSettings = new ArrayList<>();
        for (Setting<?> setting : settings) {
            if (!setting.isHidden()) {
                visibleSettings.add(setting);
            }
        }

        for (int i = 0; i < visibleSettings.size(); i++) {
            Setting<?> setting = visibleSettings.get(i);

            // Check if this is a ModeSetting
            if (setting instanceof ModeSetting) {
                lastModeSetting = (ModeSetting) setting;
                modeSettingRowY = rowStartY;
                modeSubSettingIndex = 0;

                // Count total visible mode sub-settings
                totalVisibleModeSubSettings = 0;
                for (Mode<?> mode : lastModeSetting.getModes()) {
                    for (Setting<?> modeSetting : mode.getSettings()) {
                        if (!modeSetting.isHidden()) {
                            totalVisibleModeSubSettings++;
                        }
                    }
                }
            }

            // Check if this setting belongs to a mode
            boolean isModeSubSetting = false;
            if (lastModeSetting != null) {
                for (Mode<?> mode : lastModeSetting.getModes()) {
                    if (mode.getSettings().contains(setting)) {
                        isModeSubSetting = true;
                        break;
                    }
                }
            }

            // Handle groups - always start on new row
            if (setting.isGroup()) {
                if (column != 0) {
                    currentY = rowStartY + maxRowHeight;
                    column = 0;
                    maxRowHeight = 0;
                } else {
                    currentY = rowStartY;
                }

                currentY += 6;
                currentY = renderSettingGroup(x, currentY, width, setting.asGroup(), mouseX, mouseY);
                currentY += 6;

                rowStartY = currentY;
                column = 0;
                maxRowHeight = 0;
                lastModeSetting = null;
                continue;
            }

            double settingX;
            double settingWidth;
            double settingHeight = 0;

            if (isModeSubSetting) {
                // Force new row before first mode sub-setting
                if (modeSubSettingIndex == 0) {
                    if (column != 0) {
                        currentY = rowStartY + maxRowHeight + 4;
                        rowStartY = currentY;
                        column = 0;
                        maxRowHeight = 0;
                    } else {
                        rowStartY += maxRowHeight + 4;
                        currentY = rowStartY;
                        maxRowHeight = 0;
                    }
                }

                // Calculate indented grid position
                double indentedX = x + METADATA_INDENT;
                double indentedWidth = width - METADATA_INDENT;
                double indentedColumnWidth = (indentedWidth - GRID_GAP) / GRID_COLUMNS;

                settingX = indentedX + (column * (indentedColumnWidth + GRID_GAP));
                settingWidth = indentedColumnWidth;

                // Draw tree structure (only for first column)
                if (column == 0) {
                    double treeLineX = indentedX - 16;
                    boolean isLastRow = (modeSubSettingIndex + (GRID_COLUMNS - column) >= totalVisibleModeSubSettings);

                    // Vertical line from ModeSetting
                    if (modeSubSettingIndex == 0) {
                        Leapfrog.NANOVG.drawLine(
                                (float) treeLineX, (float) (modeSettingRowY + SETTING_HEIGHT),
                                (float) treeLineX, (float) (rowStartY + 11),
                                TREE_LINE_COLOR, 1.0f
                        );
                    } else {
                        Leapfrog.NANOVG.drawLine(
                                (float) treeLineX, (float) (rowStartY - 4),
                                (float) treeLineX, (float) (rowStartY + 11),
                                TREE_LINE_COLOR, 1.0f
                        );
                    }

                    // Horizontal connector
                    Leapfrog.NANOVG.drawLine(
                            (float) treeLineX, (float) (rowStartY + 11),
                            (float) (treeLineX + 8), (float) (rowStartY + 11),
                            TREE_LINE_COLOR, 1.0f
                    );

                    // If NOT the last row, extend vertical line down
                    if (!isLastRow) {
                        Leapfrog.NANOVG.drawLine(
                                (float) treeLineX, (float) (rowStartY + 11),
                                (float) treeLineX, (float) (rowStartY + SETTING_HEIGHT + 4),
                                TREE_LINE_COLOR, 1.0f
                        );
                    }
                }

                modeSubSettingIndex++;
            } else {
                // Normal settings - standard grid
                if (lastModeSetting != null && modeSubSettingIndex > 0) {
                    if (column != 0) {
                        currentY = rowStartY + maxRowHeight + 4;
                        rowStartY = currentY;
                        column = 0;
                        maxRowHeight = 0;
                    }
                    lastModeSetting = null;
                    modeSubSettingIndex = 0;
                }

                settingX = x + (column * (columnWidth + GRID_GAP));
                settingWidth = columnWidth;
            }

            // Render settings based on type (same as ModuleContentRenderer)
            if (setting instanceof BooleanSetting) {
                booleanRenderer.render(settingX, rowStartY, settingWidth, (BooleanSetting) setting, mouseX, mouseY);
                settingHeight = 20;
                renderedItems.add(new RenderedItem(setting, settingX, rowStartY, settingWidth, settingHeight, false));
            } else if (setting instanceof BindSetting) {
                bindRenderer.render(settingX, rowStartY, settingWidth, (BindSetting) setting, mouseX, mouseY);
                settingHeight = 20;
                renderedItems.add(new RenderedItem(setting, settingX, rowStartY, settingWidth, settingHeight, false));
            } else if (setting instanceof NumberSetting) {
                numberRenderer.render(settingX, rowStartY, settingWidth, (NumberSetting) setting, mouseX, mouseY);
                settingHeight = 28;
                renderedItems.add(new RenderedItem(setting, settingX, rowStartY, settingWidth, settingHeight, false));
            } else if (setting instanceof ModeSetting) {
                double modeHeight = modeRenderer.render(settingX, rowStartY, settingWidth, (ModeSetting) setting, mouseX, mouseY);
                settingHeight = modeHeight - 4;
                renderedItems.add(new RenderedItem(setting, settingX, rowStartY, settingWidth, settingHeight, false));
            } else if (setting instanceof StringSetting) {
                double stringHeight = stringRenderer.render(settingX, rowStartY, settingWidth, (StringSetting) setting, mouseX, mouseY);
                settingHeight = stringHeight - 4;
                renderedItems.add(new RenderedItem(setting, settingX, rowStartY, settingWidth, settingHeight, false));
            } else if (setting instanceof ColorSetting) {
                double colorHeight = colorPickerRenderer.render(settingX, rowStartY, settingWidth, (ColorSetting) setting, mouseX, mouseY);
                settingHeight = colorHeight;
                renderedItems.add(new RenderedItem(setting, settingX, rowStartY, settingWidth, settingHeight, false));
            } else if (setting instanceof BoundNumberSetting) {
                boundNumberRenderer.render(settingX, rowStartY, settingWidth, (BoundNumberSetting) setting, mouseX, mouseY);
                settingHeight = 28;
                renderedItems.add(new RenderedItem(setting, settingX, rowStartY, settingWidth, settingHeight, false));
            }

            maxRowHeight = Math.max(maxRowHeight, settingHeight);

            // Move to next column/row
            column++;
            if (column >= GRID_COLUMNS) {
                column = 0;
                rowStartY += maxRowHeight + 4;
                currentY = rowStartY;
                maxRowHeight = 0;
            }
        }

        // Return final Y position
        if (column != 0) {
            return rowStartY + maxRowHeight + 4;
        }
        return currentY;
    }

    private double renderSettingGroup(double x, double y, double width, SettingGroup group,
                                      double mouseX, double mouseY) {
        if (group == null) return y;

        boolean isExpanded = groupExpanded.getOrDefault(group, false);
        Animation expandAnim = groupAnimations.computeIfAbsent(group,
                g -> new Animation(200f, isExpanded, Easing.CUBIC_OUT));
        expandAnim.setState(isExpanded);

        // Group header
        double headerHeight = 24;
        boolean isHovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + headerHeight;

        // Background & border
        Color bgColor = isHovered ? new Color(35, 35, 40, 255) : new Color(30, 30, 35, 255);
        Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) headerHeight, 4, bgColor);

        Color borderColor = isHovered ? new Color(55, 55, 65, 255) : new Color(45, 45, 52, 255);
        Leapfrog.NANOVG.drawRoundedRectOutline((float) x, (float) y, (float) width, (float) headerHeight, 4, borderColor, 1.0f);

        // Dropdown icon
        Color iconColor = isHovered ? TEXT_COLOR : TEXT_DIM;
        renderDropdownIcon(x + 8, y + headerHeight / 2 - DROPDOWN_SIZE / 2, isExpanded, iconColor);

        // Group name
        Leapfrog.NANOVG.drawText(group.getName(), (float) (x + 8 + DROPDOWN_SIZE + 6), (float) (y + headerHeight / 2 + 1), "default", 10,
                isHovered ? TEXT_COLOR : TEXT_DIM);

        renderedItems.add(new RenderedItem(group, x, y, width, headerHeight, true));

        double currentY = y + headerHeight;
        double animFactor = expandAnim.getAnimationFactor();

        // Render expanded content with animation
        if (animFactor > 0.01) {
            double groupSettingsX = x + 16;
            double groupSettingsWidth = width - 16;

            double contentStartY = currentY + 4;
            double contentEndY = renderSettingsGrid(groupSettingsX, contentStartY, groupSettingsWidth,
                    group.getSettings(), mouseX, mouseY);

            double contentHeight = contentEndY - contentStartY;
            double animatedHeight = contentHeight * animFactor;

            currentY = contentStartY + animatedHeight;
        }

        return currentY;
    }

    private void renderDropdownIcon(double x, double y, boolean isExpanded, Color tintColor) {
        if (dropdownIconHandle == null) {
            Identifier iconIdentifier = Identifier.of("leapfrog", "textures/icons/dropdown. png");
            dropdownIconHandle = Leapfrog.NANOVG.createImage(iconIdentifier.toString(), false);

            if (dropdownIconHandle == 0) {
                Leapfrog.LOGGER.error("Failed to load dropdown icon");
                String arrow = isExpanded ? "▼" : "▶";
                Leapfrog.NANOVG.drawText(arrow, (float) x, (float) (y + DROPDOWN_SIZE / 2 + 1), "default", 10, tintColor);
                return;
            }
        }

        long vg = Leapfrog.NANOVG.getContext();
        Leapfrog.NANOVG.saveState();

        float iconX = (float) x;
        float iconY = (float) y;

        if (!isExpanded) {
            Leapfrog.NANOVG.translate(iconX + DROPDOWN_SIZE / 2, iconY + DROPDOWN_SIZE / 2);
            Leapfrog.NANOVG.rotate((float) Math.toRadians(-90));
            drawIcon(dropdownIconHandle, -DROPDOWN_SIZE / 2, -DROPDOWN_SIZE / 2, DROPDOWN_SIZE, tintColor);
        } else {
            drawIcon(dropdownIconHandle, iconX, iconY, DROPDOWN_SIZE, tintColor);
        }

        Leapfrog.NANOVG.restoreState();
    }

    private void drawIcon(int imageHandle, float x, float y, float size, Color tintColor) {
        if (imageHandle == 0) return;

        long vg = Leapfrog.NANOVG.getContext();
        org.lwjgl.nanovg.NVGPaint paint = org.lwjgl.nanovg.NVGPaint.create();
        NanoVG.nvgImagePattern(vg, x, y, size, size, 0, imageHandle, 1.0f, paint);

        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRect(vg, x, y, size, size);

        NanoVG.nvgGlobalAlpha(vg, tintColor.getAlpha() / 255.0f);
        NanoVG.nvgFillPaint(vg, paint);
        NanoVG.nvgFill(vg);
        NanoVG.nvgGlobalAlpha(vg, 1.0f);
    }

    // Mouse/keyboard handlers
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (stringRenderer.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        return bindRenderer.keyPressed(keyCode, scanCode, modifiers);
    }

    public boolean charTyped(char character, int modifiers) {
        return stringRenderer.charTyped(character, modifiers);
    }

    public boolean handleSettingClick(double mouseX, double mouseY, int button) {
        if (currentElement == null) return false;

        // NO adjustment - use raw mouse coordinates
        for (RenderedItem item : renderedItems) {
            if (mouseX < item.x || mouseX > item.x + item.width || mouseY < item.y || mouseY > item.y + item.height)
                continue;

            if (item.isGroup && item.setting instanceof SettingGroup) {
                SettingGroup group = (SettingGroup) item.setting;
                groupExpanded.put(group, !groupExpanded.getOrDefault(group, false));
                return true;
            }

            if (item.setting instanceof BooleanSetting) {
                return booleanRenderer.mouseClicked(item.x, item.y, item.width,
                        (BooleanSetting) item.setting, mouseX, mouseY, button);
            }
            if (item.setting instanceof BindSetting) {
                return bindRenderer.mouseClicked(item.x, item.y, item.width,
                        (BindSetting) item.setting, mouseX, mouseY, button);
            }
            if (item.setting instanceof NumberSetting) {
                return numberRenderer.mouseClicked(item.x, item.y, item.width,
                        (NumberSetting) item.setting, mouseX, mouseY, button);
            }
            if (item.setting instanceof ModeSetting) {
                return modeRenderer.mouseClicked(item.x, item.y, item.width,
                        (ModeSetting) item.setting, mouseX, mouseY, button);
            }
            if (item.setting instanceof StringSetting) {
                return stringRenderer.mouseClicked(item.x, item.y, item.width,
                        (StringSetting) item.setting, mouseX, mouseY, button);
            }
            if (item.setting instanceof ColorSetting) {
                return colorPickerRenderer.mouseClicked(item.x, item.y, item.width,
                        (ColorSetting) item.setting, mouseX, mouseY, button);
            }
            if (item.setting instanceof BoundNumberSetting) {
                return boundNumberRenderer.mouseClicked(item.x, item.y, item.width,
                        (BoundNumberSetting) item.setting, mouseX, mouseY, button);
            }
        }

        return false;
    }

    public boolean handleMouseDragged(double mouseX, double mouseY) {
        for (RenderedItem item : renderedItems) {
            if (item.setting instanceof NumberSetting) {
                if (numberRenderer.mouseDragged(item.x, item.y, item.width,
                        (NumberSetting) item.setting, mouseX, mouseY)) {
                    return true;
                }
            }
            if (item.setting instanceof ColorSetting) {
                if (colorPickerRenderer.mouseDragged(item.x, item.y, item.width,
                        (ColorSetting) item.setting, mouseX, mouseY)) {
                    return true;
                }
            }
            if (item.setting instanceof BoundNumberSetting) {
                if (boundNumberRenderer.mouseDragged(item.x, item.y, item.width,
                        (BoundNumberSetting) item.setting, mouseX, mouseY)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean handleMouseReleased(double mouseX, double mouseY, int button) {
        boolean handled = false;
        for (RenderedItem item : renderedItems) {
            if (item.setting instanceof NumberSetting) {
                if (numberRenderer.mouseReleased(item.x, item.y, item.width,
                        (NumberSetting) item.setting, mouseX, mouseY, button)) {
                    handled = true;
                }
            }
            if (colorPickerRenderer.mouseReleased(button)) {
                handled = true;
            }
            if (item.setting instanceof BoundNumberSetting) {
                if (boundNumberRenderer.mouseReleased(item.x, item.y, item.width,
                        (BoundNumberSetting) item.setting, mouseX, mouseY, button)) {
                    handled = true;
                }
            }
        }
        return handled;
    }

    @Override
    protected String getItemName(SettingHolder item) {
        return ((Element) item).getName();
    }

    @Override
    protected double calculateTreeLineHeight(SettingHolder item) {
        return calculateElementInfoTreeLineHeight((Element) item);
    }

    private double calculateElementInfoTreeLineHeight(Element element) {
        return 28 + (getMetadataRowCount(element) - 1) * 22 + 11;
    }

    @Override
    protected void renderMetadata(double x, double currentY, double lineX, SettingHolder item) {
        Element element = (Element) item;
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        int rowIndex = 0;
        int totalRows = getMetadataRowCount(element);

        if (element.getDescription() != null && !element.getDescription().isEmpty()) {
            renderTreeItem(x, currentY, lineX, "Description", element.getDescription(), TEXT_COLOR, rowIndex == totalRows - 1);
            currentY += 22;
            rowIndex++;
        }

        renderTreeItem(x, currentY, lineX, "Type", "HUD Element", TEXT_COLOR, rowIndex == totalRows - 1);
        currentY += 22;
        rowIndex++;

        String status = element.isToggled() ? "Enabled" : "Disabled";
        renderTreeItem(x, currentY, lineX, "Status", status, element.isToggled() ? accentMain : TEXT_DIM, true);
    }

    private int getMetadataRowCount(Element element) {
        int count = 2; // Type + Status
        if (element.getDescription() != null && !element.getDescription().isEmpty()) count++;
        return count;
    }

    public static void cleanup() {
        if (dropdownIconHandle != null && dropdownIconHandle != 0) {
            Leapfrog.NANOVG.deleteImage(dropdownIconHandle);
            dropdownIconHandle = null;
        }
    }

    private static class RenderedItem {
        Object setting;
        double x, y, width, height;
        boolean isGroup;

        RenderedItem(Object setting, double x, double y, double width, double height, boolean isGroup) {
            this.setting = setting;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.isGroup = isGroup;
        }
    }

}