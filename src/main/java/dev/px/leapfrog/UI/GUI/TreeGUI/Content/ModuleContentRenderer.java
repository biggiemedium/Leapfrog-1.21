package dev.px.  leapfrog.UI.   GUI.   TreeGUI.   Content;

import dev.px.leapfrog. Leapfrog;
import dev.px.leapfrog. Module.   Module;
import dev.px.  leapfrog.Module.  api.SubType;
import dev.px. leapfrog.Setting.  Impl.  BindSetting;
import dev.  px.leapfrog.Setting. Impl.BooleanSetting;
import dev.px.  leapfrog.Setting.Setting;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings.   BindSettingRenderer;
import dev.px.leapfrog.UI.   GUI.TreeGUI.Content.  Settings.BooleanSettingRenderer;

import java.awt.Color;

/**
 * Renderer for Module content
 */
public class ModuleContentRenderer extends ContentRenderer {

    private final BooleanSettingRenderer booleanRenderer = new BooleanSettingRenderer();
    private final BindSettingRenderer bindRenderer = new BindSettingRenderer();

    // Store positions for click handling
    private double drawnSettingX, drawnSettingY, drawnSettingWidth;
    private double keybindSettingX, keybindSettingY, keybindSettingWidth;
    private Module currentModule;

    // Store content area bounds for scissor checking
    private double contentAreaY;
    private double contentAreaHeight;

    @Override
    public void render(double x, double y, double width, double height, SettingHolder item) {
        if (!(item instanceof Module)) return;

        Module module = (Module) item;
        this.currentModule = module;
        this.contentAreaY = y;
        this.contentAreaHeight = height;

        double currentY = y + PADDING + 8 - scrollOffset;
        double startY = currentY;

        // Module name section
        double moduleTreeLineHeight = calculateModuleInfoTreeLineHeight(module);
        currentY = renderModuleInfoSection(x, currentY, module, moduleTreeLineHeight);

        // Default Settings section
        currentY += 16;
        double settingsTreeLineHeight = calculateSettingsTreeLineHeight(module);
        currentY = renderDefaultSettingsSection(x, currentY, width, module, settingsTreeLineHeight);

        // Update max scroll
        maxScroll = Math.max(0, currentY - startY - height + PADDING * 2);
    }

    private double renderModuleInfoSection(double x, double currentY, Module module, double treeLineHeight) {
        Color accentMain = Leapfrog.COLOR.  getClientColor().getMainColor();
        double accentBarX = x + ACCENT_BAR_OFFSET;
        double titleTextX = x + PADDING + TITLE_TEXT_OFFSET;

        // Vertical accent bar
        Leapfrog.NANOVG.drawLine(
                (float) accentBarX, (float) currentY,
                (float) accentBarX, (float) (currentY + treeLineHeight),
                TREE_LINE_COLOR, 1.5f
        );

        // Module name
        Leapfrog.NANOVG.drawText(
                module.getName(),
                (float) titleTextX,
                (float) (currentY + 8),
                16,
                accentMain
        );

        currentY += 20;

        // Underline
        double underlineStartX = accentBarX;
        double underlineEndX = titleTextX + getTextWidth(module.getName(), 16) + 40;
        Leapfrog.NANOVG.drawLine(
                (float) underlineStartX, (float) currentY,
                (float) underlineEndX, (float) currentY,
                TREE_LINE_COLOR, 1.5f
        );

        Leapfrog.NANOVG.drawLine(
                (float) accentBarX, (float) currentY,
                (float) underlineStartX, (float) currentY,
                TREE_LINE_COLOR, 1.5f
        );

        currentY += 8;

        // Render metadata
        double lineX = x + TREE_LINE_OFFSET;
        renderMetadata(x, currentY, lineX, module);

        return currentY + getMetadataRowCount(module) * 22;
    }

    private double renderDefaultSettingsSection(double x, double currentY, double contentWidth, Module module, double treeLineHeight) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double accentBarX = x + ACCENT_BAR_OFFSET;
        double titleTextX = x + PADDING + TITLE_TEXT_OFFSET;

        // Vertical accent bar for settings section
        Leapfrog.   NANOVG.drawLine(
                (float) accentBarX, (float) currentY,
                (float) accentBarX, (float) (currentY + treeLineHeight),
                TREE_LINE_COLOR, 1.5f
        );

        // Section title
        Leapfrog.  NANOVG.drawText(
                "Default Settings",
                (float) titleTextX,
                (float) (currentY + 8),
                13,
                accentMain
        );

        currentY += 18;

        // Underline
        double underlineStartX = accentBarX;
        double underlineEndX = titleTextX + getTextWidth("Default Settings", 13) + 40;
        Leapfrog. NANOVG.drawLine(
                (float) underlineStartX, (float) currentY,
                (float) underlineEndX, (float) currentY,
                TREE_LINE_COLOR, 1.5f
        );

        Leapfrog. NANOVG.drawLine(
                (float) accentBarX, (float) currentY,
                (float) underlineStartX, (float) currentY,
                TREE_LINE_COLOR, 1.5f
        );

        currentY += 12;

        // Render Drawn and Keybind horizontally
        double settingsX = x + PADDING + 20;
        double settingsWidth = contentWidth - PADDING * 2 - 30;

        // Split width in half for horizontal layout
        double halfWidth = settingsWidth / 2 - 8; // 8px gap between them

        // Drawn setting (left side)
        if (module.getDrawn() != null) {
            drawnSettingX = settingsX;
            drawnSettingY = currentY;
            drawnSettingWidth = halfWidth;
            booleanRenderer.render(drawnSettingX, drawnSettingY, drawnSettingWidth, module.getDrawn(), 0, 0);
        }

        // Keybind setting (right side)
        if (module.  getKeybind() != null) {
            keybindSettingX = settingsX + halfWidth + 16; // 16px gap
            keybindSettingY = currentY;
            keybindSettingWidth = halfWidth;
            bindRenderer.render(keybindSettingX, keybindSettingY, keybindSettingWidth, module.getKeybind(), 0, 0);
        }

        currentY += 24; // Height of one row

        return currentY;
    }

    /**
     * Handle mouse clicks on settings
     */
    public boolean handleSettingClick(double mouseX, double mouseY, int button) {
        if (currentModule == null) return false;

        // Check drawn setting
        if (currentModule. getDrawn() != null) {
            if (booleanRenderer.mouseClicked(drawnSettingX, drawnSettingY, drawnSettingWidth,
                    currentModule.getDrawn(), mouseX, mouseY, button)) {
                return true;
            }
        }

        // Check keybind setting
        if (currentModule.getKeybind() != null) {
            if (bindRenderer.mouseClicked(keybindSettingX, keybindSettingY, keybindSettingWidth,
                    currentModule.getKeybind(), mouseX, mouseY, button)) {
                return true;
            }
        }

        return false;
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
        double height = 28;
        int rowCount = getMetadataRowCount(module);
        height += (rowCount - 1) * 22 + 11;
        return height;
    }

    private double calculateSettingsTreeLineHeight(Module module) {
        double height = 30; // Title + underline + spacing

        // Only Drawn and Keybind, rendered horizontally
        if (module.   getDrawn() != null || module.getKeybind() != null) {
            height += 24; // One row height
        }

        return height;
    }

    @Override
    protected void renderMetadata(double x, double currentY, double lineX, SettingHolder item) {
        Module module = (Module) item;
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        int rowIndex = 0;
        int totalRows = getMetadataRowCount(module);

        // Description
        if (module.getDescription() != null && !module. getDescription().isEmpty()) {
            renderTreeItem(x, currentY, lineX, "Description", module.getDescription(), TEXT_COLOR, rowIndex == totalRows - 1);
            currentY += 22;
            rowIndex++;
        }

        // Type
        renderTreeItem(x, currentY, lineX, "Type", module.   getType().name(), TEXT_COLOR, rowIndex == totalRows - 1);
        currentY += 22;
        rowIndex++;

        // SubType
        SubType subType = module.getClass().getAnnotation(Module.ModuleInterface.class).subType();
        if (subType == SubType.   NONE) {
            subType = module.getType().getDefaultSubType();
        }
        if (subType != SubType.   NONE) {
            renderTreeItem(x, currentY, lineX, "SubType", subType.getDisplayName(), TEXT_COLOR, rowIndex == totalRows - 1);
            currentY += 22;
            rowIndex++;
        }

        // Status
        String status = module.isToggled() ? "Enabled" : "Disabled";
        Color statusColor = module.isToggled() ? accentMain : TEXT_DIM;
        renderTreeItem(x, currentY, lineX, "Status", status, statusColor, true);
    }

    private int getMetadataRowCount(Module module) {
        int count = 2; // Type + Status

        if (module.getDescription() != null && !module.getDescription().isEmpty()) {
            count++;
        }

        SubType subType = module.getClass().getAnnotation(Module.ModuleInterface.class).subType();
        if (subType == SubType.NONE) {
            subType = module. getType().getDefaultSubType();
        }
        if (subType != SubType.NONE) {
            count++;
        }

        return count;
    }
}