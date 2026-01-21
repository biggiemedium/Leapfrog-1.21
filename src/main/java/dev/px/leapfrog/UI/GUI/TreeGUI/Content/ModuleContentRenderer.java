package dev.px.leapfrog.UI.GUI.TreeGUI.Content;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.SubType;
import dev.px.leapfrog.Setting.Impl.BindSetting;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Setting.SettingGroup;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings.BindSettingRenderer;
import dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings.BooleanSettingRenderer;
import dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings.ModeSettingRenderer;
import dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings.NumberSettingRenderer;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;

import java.awt.Color;
import java.util.*;

public class ModuleContentRenderer extends ContentRenderer {

    private final BooleanSettingRenderer booleanRenderer = new BooleanSettingRenderer();
    private final BindSettingRenderer bindRenderer = new BindSettingRenderer();
    private final NumberSettingRenderer numberRenderer = new NumberSettingRenderer();
    private final ModeSettingRenderer modeRenderer = new ModeSettingRenderer();

    private double drawnSettingX, drawnSettingY, drawnSettingWidth;
    private double keybindSettingX, keybindSettingY, keybindSettingWidth;
    private Module currentModule;

    // Grid & group settings
    private static final int GRID_COLUMNS = 2;
    private static final double GRID_GAP = 16;
    private static final double SETTING_HEIGHT = 24;

    private final List<RenderedItem> renderedItems = new ArrayList<>();
    private final Map<SettingGroup, Boolean> groupExpanded = new HashMap<>();
    private final Map<SettingGroup, Animation> groupAnimations = new HashMap<>();

    @Override
    public void render(double x, double y, double width, double height, SettingHolder item) {
        render(x, y, width, height, item, 0, 0);
    }

    public void render(double x, double y, double width, double height, SettingHolder item, double mouseX, double mouseY) {
        if (!(item instanceof Module)) return;

        Module module = (Module) item;
        this.currentModule = module;
        renderedItems.clear();

        double currentY = y + PADDING + 8 - scrollOffset;
        double startY = currentY;

        // Module info section
        double moduleTreeLineHeight = calculateModuleInfoTreeLineHeight(module);
        currentY = renderModuleInfoSection(x, currentY, module, moduleTreeLineHeight);

        // Default settings section
        currentY += 16;
        double settingsTreeLineHeight = calculateSettingsTreeLineHeight(module);
        currentY = renderDefaultSettingsSection(x, currentY, width, module, settingsTreeLineHeight, mouseX, mouseY);

        // Client settings section
        currentY += 16;
        currentY = renderClientSettingsSection(x, currentY, width, module, mouseX, mouseY);

        maxScroll = Math.max(0, currentY - startY - height + PADDING * 2);
    }

    private double renderModuleInfoSection(double x, double currentY, Module module, double treeLineHeight) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double accentBarX = x + ACCENT_BAR_OFFSET;
        double titleTextX = x + PADDING + TITLE_TEXT_OFFSET;

        // Vertical bar
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY,
                (float) accentBarX, (float) (currentY + treeLineHeight), TREE_LINE_COLOR, 1.5f);

        // Title
        Leapfrog.NANOVG.drawText(module.getName(), (float) titleTextX, (float) (currentY + 8), 16, accentMain);
        currentY += 20;

        // Underline
        double underlineEndX = titleTextX + getTextWidth(module.getName(), 16) + 40;
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY, (float) underlineEndX, (float) currentY, TREE_LINE_COLOR, 1.5f);
        currentY += 8;

        // Metadata
        renderMetadata(x, currentY, x + TREE_LINE_OFFSET, module);
        return currentY + getMetadataRowCount(module) * 22;
    }

    private double renderDefaultSettingsSection(double x, double currentY, double contentWidth, Module module,
                                                double treeLineHeight, double mouseX, double mouseY) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double accentBarX = x + ACCENT_BAR_OFFSET;
        double titleTextX = x + PADDING + TITLE_TEXT_OFFSET;

        // Vertical bar & title
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY,
                (float) accentBarX, (float) (currentY + treeLineHeight), TREE_LINE_COLOR, 1.5f);
        Leapfrog.NANOVG.drawText("Default Settings", (float) titleTextX, (float) (currentY + 8), 13, accentMain);
        currentY += 18;

        // Underline
        double underlineEndX = titleTextX + getTextWidth("Default Settings", 13) + 40;
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY, (float) underlineEndX, (float) currentY, TREE_LINE_COLOR, 1.5f);
        currentY += 12;

        // Render Drawn & Keybind
        double settingsX = x + PADDING + 20;
        double halfWidth = (contentWidth - PADDING * 2 - 30) / 2 - 8;

        if (module.getDrawn() != null) {
            drawnSettingX = settingsX;
            drawnSettingY = currentY;
            drawnSettingWidth = halfWidth;
            booleanRenderer.render(drawnSettingX, drawnSettingY, drawnSettingWidth, module.getDrawn(), mouseX, mouseY);
        }

        if (module.getKeybind() != null) {
            keybindSettingX = settingsX + halfWidth + 16;
            keybindSettingY = currentY;
            keybindSettingWidth = halfWidth;
            bindRenderer.render(keybindSettingX, keybindSettingY, keybindSettingWidth, module.getKeybind(), mouseX, mouseY);
        }

        return currentY + 24;
    }

    private double renderClientSettingsSection(double x, double currentY, double contentWidth, Module module,
                                               double mouseX, double mouseY) {
        List<Setting<?>> moduleSettings = new ArrayList<>();

        // Get all settings except Drawn and Keybind
        for (Setting<?> setting : module.getSettings()) {
            if (setting != module.getDrawn() && setting != module.getKeybind()) {
                moduleSettings.add(setting);
            }
        }

        if (moduleSettings.isEmpty()) return currentY;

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

        currentY = renderSettingsGrid(settingsX, currentY, settingsWidth, moduleSettings, mouseX, mouseY);

        // Draw vertical tree line for entire section
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) sectionStartY,
                (float) accentBarX, (float) currentY, TREE_LINE_COLOR, 1.5f);

        return currentY;
    }

    private double renderSettingsGrid(double x, double y, double width, List<Setting<? >> settings,
                                      double mouseX, double mouseY) {
        double currentY = y;
        double columnWidth = (width - GRID_GAP) / GRID_COLUMNS;
        int column = 0;
        double rowStartY = currentY;
        double maxRowHeight = 0;  // Track the tallest item in current row

        // Filter visible settings first
        List<Setting<?>> visibleSettings = new ArrayList<>();
        for (Setting<?> setting : settings) {
            if (!setting.isHidden()) {
                visibleSettings.add(setting);
            }
        }

        for (Setting<?> setting : visibleSettings) {
            // Handle groups - always start on new row
            if (setting. isGroup()) {
                // Complete current row if we're mid-row
                if (column != 0) {
                    currentY = rowStartY + maxRowHeight;
                    column = 0;
                    maxRowHeight = 0;
                } else {
                    // If we're at column 0 but have rendered items, move past the current row
                    currentY = rowStartY;
                }

                // Add spacing before group (reduced from 12 to 6)
                currentY += 6;

                // Render group at current Y position
                currentY = renderSettingGroup(x, currentY, width, setting. asGroup(), mouseX, mouseY);

                // Add spacing after group (reduced from 12 to 6)
                currentY += 6;

                // Reset for next row
                rowStartY = currentY;
                column = 0;
                maxRowHeight = 0;
                continue;
            }

            double settingX = x + (column * (columnWidth + GRID_GAP));
            double settingHeight = 0;

            // Render settings based on type and track height
            if (setting instanceof BooleanSetting) {
                booleanRenderer.render(settingX, rowStartY, columnWidth, (BooleanSetting) setting, mouseX, mouseY);
                settingHeight = 20;  // BooleanSetting height
                renderedItems.add(new RenderedItem(setting, settingX, rowStartY, columnWidth, settingHeight, false));
            } else if (setting instanceof BindSetting) {
                bindRenderer. render(settingX, rowStartY, columnWidth, (BindSetting) setting, mouseX, mouseY);
                settingHeight = 20;  // BindSetting height
                renderedItems.add(new RenderedItem(setting, settingX, rowStartY, columnWidth, settingHeight, false));
            } else if (setting instanceof NumberSetting) {
                numberRenderer.render(settingX, rowStartY, columnWidth, (NumberSetting) setting, mouseX, mouseY);
                settingHeight = 28;  // NumberSetting height (larger)
                renderedItems.add(new RenderedItem(setting, settingX, rowStartY, columnWidth, settingHeight, false));
            } else if (setting instanceof ModeSetting) {
                double modeHeight = modeRenderer.render(settingX, rowStartY, columnWidth, (ModeSetting) setting, mouseX, mouseY);
                settingHeight = modeHeight - 4; // Subtract the spacing that render() adds
                renderedItems.add(new RenderedItem(setting, settingX, rowStartY, columnWidth, settingHeight, false));
            }

            // Track the maximum height in this row
            maxRowHeight = Math.max(maxRowHeight, settingHeight);

            // Move to next column/row
            column++;
            if (column >= GRID_COLUMNS) {
                column = 0;
                rowStartY += maxRowHeight + 4;  // Use max height + spacing
                currentY = rowStartY;
                maxRowHeight = 0;  // Reset for next row
            }
        }

        // Return final Y position (accounting for partial rows)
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

        // Arrow & name
        String arrow = isExpanded ? "▼" : "▶";
        Leapfrog.NANOVG.drawText(arrow, (float) (x + 8), (float) (y + headerHeight / 2 + 1), "default", 10, TEXT_COLOR);
        Leapfrog.NANOVG.drawText(group.getName(), (float) (x + 24), (float) (y + headerHeight / 2 + 1), "default", 10,
                isHovered ? TEXT_COLOR : TEXT_DIM);

        renderedItems.add(new RenderedItem(group, x, y, width, headerHeight, true));

        double currentY = y + headerHeight;
        double animFactor = expandAnim.getAnimationFactor();

        // Render expanded content with animation
        if (animFactor > 0.01) {
            double groupSettingsX = x + 16;
            double groupSettingsWidth = width - 16;

            // Small gap after header
            double contentStartY = currentY + 4;
            double contentEndY = renderSettingsGrid(groupSettingsX, contentStartY, groupSettingsWidth,
                    group.getSettings(), mouseX, mouseY);

            // Calculate actual content height
            double contentHeight = contentEndY - contentStartY;

            // Apply animation factor to the height
            double animatedHeight = contentHeight * animFactor;

            // Update currentY based on animated height
            currentY = contentStartY + animatedHeight;
        }

        return currentY;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return bindRenderer.keyPressed(keyCode, scanCode, modifiers);
    }

    public boolean handleSettingClick(double mouseX, double mouseY, int button) {
        if (currentModule == null) return false;

        // Check default settings
        if (currentModule.getDrawn() != null && booleanRenderer.mouseClicked(drawnSettingX, drawnSettingY,
                drawnSettingWidth, currentModule.getDrawn(), mouseX, mouseY, button)) return true;

        if (currentModule.getKeybind() != null && bindRenderer.mouseClicked(keybindSettingX, keybindSettingY,
                keybindSettingWidth, currentModule.getKeybind(), mouseX, mouseY, button)) return true;

        // Check rendered items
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
            if (item. setting instanceof ModeSetting) {
                return modeRenderer.mouseClicked(item.x, item.y, item.width,
                        (ModeSetting) item.setting, mouseX, mouseY, button);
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
        }
        return handled;
    }

    @Override
    protected String getItemName(SettingHolder item) {
        return ((Module) item).getName();
    }

    @Override
    protected double calculateTreeLineHeight(SettingHolder item) {
        return 0;
    }

    private double calculateModuleInfoTreeLineHeight(Module module) {
        return 28 + (getMetadataRowCount(module) - 1) * 22 + 11;
    }

    private double calculateSettingsTreeLineHeight(Module module) {
        return (module.getDrawn() != null || module.getKeybind() != null) ? 54 : 30;
    }

    @Override
    protected void renderMetadata(double x, double currentY, double lineX, SettingHolder item) {
        Module module = (Module) item;
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        int rowIndex = 0;
        int totalRows = getMetadataRowCount(module);

        if (module.getDescription() != null && !module.getDescription().isEmpty()) {
            renderTreeItem(x, currentY, lineX, "Description", module.getDescription(), TEXT_COLOR, rowIndex == totalRows - 1);
            currentY += 22;
            rowIndex++;
        }

        renderTreeItem(x, currentY, lineX, "Type", module.getType().name(), TEXT_COLOR, rowIndex == totalRows - 1);
        currentY += 22;
        rowIndex++;

        SubType subType = module.getClass().getAnnotation(Module.ModuleInterface.class).subType();
        if (subType == SubType.NONE) subType = module.getType().getDefaultSubType();
        if (subType != SubType.NONE) {
            renderTreeItem(x, currentY, lineX, "SubType", subType.getDisplayName(), TEXT_COLOR, rowIndex == totalRows - 1);
            currentY += 22;
            rowIndex++;
        }

        String status = module.isToggled() ? "Enabled" : "Disabled";
        renderTreeItem(x, currentY, lineX, "Status", status, module.isToggled() ? accentMain : TEXT_DIM, true);
    }

    private int getMetadataRowCount(Module module) {
        int count = 2;
        if (module.getDescription() != null && !module.getDescription().isEmpty()) count++;

        SubType subType = module.getClass().getAnnotation(Module.ModuleInterface.class).subType();
        if (subType == SubType.NONE) subType = module.getType().getDefaultSubType();
        if (subType != SubType.NONE) count++;

        return count;
    }

    // Unified rendered item class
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