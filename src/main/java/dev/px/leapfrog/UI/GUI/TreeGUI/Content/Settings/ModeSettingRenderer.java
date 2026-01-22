package dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.util.Identifier;
import org.lwjgl.nanovg.NanoVG;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Renderer for ModeSetting (expandable combobox)
 */
public class ModeSettingRenderer extends SettingRenderer<ModeSetting> {

    private static final double MINIMAL_HEIGHT = 20;
    private static final double OPTION_HEIGHT = 18;
    private static final double MAX_VISIBLE_OPTIONS = 5;
    private static final int DROPDOWN_SIZE = 8;

    private final Map<ModeSetting, Animation> hoverAnimations = new HashMap<>();
    private final Map<ModeSetting, Boolean> expandedStates = new HashMap<>();
    private final Map<ModeSetting, Animation> expandAnimations = new HashMap<>();
    private final Map<ModeSetting, Integer> hoveredOptionIndex = new HashMap<>();

    // Image cache for dropdown icon
    private static Integer dropdownIconHandle = null;

    @Override
    public double render(double x, double y, double width, ModeSetting setting, double mouseX, double mouseY) {
        Color accentMain = getAccentColor();
        boolean isExpanded = expandedStates.getOrDefault(setting, false);

        // Get or create expand animation
        Animation expandAnim = expandAnimations.computeIfAbsent(setting,
                s -> new Animation(200f, false, Easing.CUBIC_OUT));
        expandAnim.setState(isExpanded);

        boolean isHeaderHovered = isMouseOver(mouseX, mouseY, x, y, width, MINIMAL_HEIGHT);

        // Get or create hover animation
        Animation hoverAnim = hoverAnimations.computeIfAbsent(setting,
                s -> new Animation(150f, false, Easing.CUBIC_OUT));
        hoverAnim.setState(isHeaderHovered);

        // Header background with hover effect
        double hoverFactor = hoverAnim.getAnimationFactor();
        Color bgColor = new Color(28, 28, 34, 255);
        if (hoverFactor > 0.01) {
            int r = (int) (bgColor.getRed() + (10 * hoverFactor));
            int g = (int) (bgColor.getGreen() + (10 * hoverFactor));
            int b = (int) (bgColor.getBlue() + (10 * hoverFactor));
            bgColor = new Color(r, g, b, 255);
        }

        Leapfrog.NANOVG.drawRoundedRect(
                (float) x, (float) y,
                (float) width, (float) MINIMAL_HEIGHT,
                4, bgColor
        );

        // Border with hover glow
        Color borderColor = new Color(45, 45, 52, 255);
        if (hoverFactor > 0.01) {
            int r = (int) (borderColor.getRed() + ((accentMain.getRed() - borderColor.getRed()) * hoverFactor * 0.3));
            int g = (int) (borderColor.getGreen() + ((accentMain.getGreen() - borderColor.getGreen()) * hoverFactor * 0.3));
            int b = (int) (borderColor.getBlue() + ((accentMain.getBlue() - borderColor.getBlue()) * hoverFactor * 0.3));
            borderColor = new Color(r, g, b, 255);
        }

        Leapfrog.NANOVG.drawRoundedRectOutline(
                (float) x, (float) y,
                (float) width, (float) MINIMAL_HEIGHT,
                4, borderColor, 1.0f
        );

        long vg = Leapfrog.NANOVG.getContext();

        // Setting name on the left
        Color textColor = isHeaderHovered ? TEXT_COLOR : TEXT_DIM;
        Leapfrog.NANOVG.saveState();
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);
        Leapfrog.NANOVG.drawText(
                setting.getName(),
                (float) (x + 8),
                (float) (y + MINIMAL_HEIGHT / 2),
                "default",
                9,
                textColor
        );
        Leapfrog.NANOVG.restoreState();

        // Current mode value on the right
        String currentMode = setting.getValue() != null ? setting.getValue().getName() : "None";

        Leapfrog.NANOVG.saveState();
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_RIGHT | NanoVG.NVG_ALIGN_MIDDLE);
        Leapfrog.NANOVG.drawText(
                currentMode,
                (float) (x + width - 20),
                (float) (y + MINIMAL_HEIGHT / 2),
                "default",
                9,
                isHeaderHovered ? accentMain : TEXT_DIM
        );
        Leapfrog.NANOVG.restoreState();

        // Animated dropdown icon
        Color iconColor = isHeaderHovered ? accentMain : TEXT_DIM;
        renderDropdownIcon(x + width - 8 - DROPDOWN_SIZE, y + MINIMAL_HEIGHT / 2 - DROPDOWN_SIZE / 2, isExpanded, iconColor);

        // Calculate total height with animation
        double expandFactor = expandAnim.getAnimationFactor();
        double totalHeight = MINIMAL_HEIGHT;

        if (expandFactor > 0.01) {
            List<Mode<?>> modes = setting.getModes();
            int visibleCount = Math.min(modes.size(), (int) MAX_VISIBLE_OPTIONS);
            double dropdownHeight = visibleCount * OPTION_HEIGHT + 4; // 4px padding
            double animatedDropdownHeight = dropdownHeight * expandFactor;

            // Dropdown background
            double dropdownY = y + MINIMAL_HEIGHT + 2;
            Color dropdownBg = new Color(25, 25, 30, 255);

            Leapfrog.NANOVG.drawRoundedRect(
                    (float) x, (float) dropdownY,
                    (float) width, (float) animatedDropdownHeight,
                    4, dropdownBg
            );

            Leapfrog.NANOVG.drawRoundedRectOutline(
                    (float) x, (float) dropdownY,
                    (float) width, (float) animatedDropdownHeight,
                    4, new Color(45, 45, 52, 255), 1.0f
            );

            // Render options with fade-in effect
            if (expandFactor > 0.3) {
                double optionAlpha = Math.min(1.0, (expandFactor - 0.3) / 0.7);
                renderOptions(x, dropdownY + 2, width, setting, mouseX, mouseY, optionAlpha);
            }

            totalHeight += animatedDropdownHeight + 2;
        }

        return totalHeight + 4;
    }

    /**
     * Render the dropdown icon using the dropdown. png texture
     */
    private void renderDropdownIcon(double x, double y, boolean isExpanded, Color tintColor) {
        // Load icon if not cached
        if (dropdownIconHandle == null) {
            Identifier iconIdentifier = Identifier.of("leapfrog", "textures/icons/dropdown.png");
            dropdownIconHandle = Leapfrog.NANOVG.createImage(iconIdentifier.toString(), false);

            if (dropdownIconHandle == 0) {
                Leapfrog.LOGGER.error("Failed to load dropdown icon");
                return;
            }
        }

        long vg = Leapfrog.NANOVG.getContext();

        Leapfrog.NANOVG.saveState();

        float iconX = (float) x;
        float iconY = (float) y;

        if (!isExpanded) {
            // Rotate 90 degrees right when collapsed (pointing right >)
            Leapfrog.NANOVG.translate(iconX + DROPDOWN_SIZE / 2, iconY + DROPDOWN_SIZE / 2);
            Leapfrog.NANOVG.rotate((float) Math.toRadians(-90));
            drawIcon(dropdownIconHandle, -DROPDOWN_SIZE / 2, -DROPDOWN_SIZE / 2, DROPDOWN_SIZE, tintColor);
        } else {
            // Down (V) when expanded
            drawIcon(dropdownIconHandle, iconX, iconY, DROPDOWN_SIZE, tintColor);
        }

        Leapfrog.NANOVG.restoreState();
    }

    /**
     * Draw an image icon with color tinting
     */
    private void drawIcon(int imageHandle, float x, float y, float size, Color tintColor) {
        if (imageHandle == 0) return;

        long vg = Leapfrog.NANOVG.getContext();

        // Create image pattern
        org.lwjgl.nanovg.NVGPaint paint = org.lwjgl.nanovg.NVGPaint.create();
        NanoVG.nvgImagePattern(vg, x, y, size, size, 0, imageHandle, 1.0f, paint);

        // Apply color tint
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRect(vg, x, y, size, size);

        // Set global alpha for tinting
        NanoVG.nvgGlobalAlpha(vg, tintColor.getAlpha() / 255.0f);
        NanoVG.nvgFillPaint(vg, paint);
        NanoVG.nvgFill(vg);
        NanoVG.nvgGlobalAlpha(vg, 1.0f);
    }

    private void renderOptions(double x, double y, double width, ModeSetting setting,
                               double mouseX, double mouseY, double alpha) {
        List<Mode<?>> modes = setting.getModes();
        Mode<?> currentMode = setting.getValue();
        Color accentMain = getAccentColor();
        long vg = Leapfrog.NANOVG.getContext();

        int hoveredIndex = -1;
        for (int i = 0; i < modes.size() && i < MAX_VISIBLE_OPTIONS; i++) {
            double optionY = y + (i * OPTION_HEIGHT);
            boolean isHovered = mouseX >= x && mouseX <= x + width &&
                    mouseY >= optionY && mouseY <= optionY + OPTION_HEIGHT;

            if (isHovered) {
                hoveredIndex = i;
            }

            Mode<?> mode = modes.get(i);
            boolean isSelected = mode == currentMode;

            // Option background on hover
            if (isHovered) {
                Color hoverBg = new Color(35, 35, 40, (int) (200 * alpha));
                Leapfrog.NANOVG.drawRect(
                        (float) (x + 2), (float) optionY,
                        (float) (width - 4), (float) OPTION_HEIGHT,
                        hoverBg
                );
            }

            // Selected indicator
            if (isSelected) {
                Leapfrog.NANOVG.drawRect(
                        (float) (x + 2), (float) optionY,
                        (float) 2, (float) OPTION_HEIGHT,
                        new Color(accentMain.getRed(), accentMain.getGreen(), accentMain.getBlue(), (int) (255 * alpha))
                );
            }

            // Option text
            Color optionColor;
            if (isSelected) {
                optionColor = new Color(accentMain.getRed(), accentMain.getGreen(), accentMain.getBlue(), (int) (255 * alpha));
            } else if (isHovered) {
                optionColor = new Color(TEXT_COLOR.getRed(), TEXT_COLOR.getGreen(), TEXT_COLOR.getBlue(), (int) (255 * alpha));
            } else {
                optionColor = new Color(TEXT_DIM.getRed(), TEXT_DIM.getGreen(), TEXT_DIM.getBlue(), (int) (200 * alpha));
            }

            Leapfrog.NANOVG.saveState();
            NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);
            Leapfrog.NANOVG.drawText(
                    mode.getName(),
                    (float) (x + (isSelected ? 10 : 8)),
                    (float) (optionY + OPTION_HEIGHT / 2),
                    "default",
                    8,
                    optionColor
            );
            Leapfrog.NANOVG.restoreState();
        }

        hoveredOptionIndex.put(setting, hoveredIndex);
    }

    @Override
    public boolean mouseClicked(double x, double y, double width, ModeSetting setting, double mouseX, double mouseY, int button) {
        if (button != 0) return false;

        boolean isExpanded = expandedStates.getOrDefault(setting, false);

        // Check header click
        if (isMouseOver(mouseX, mouseY, x, y, width, MINIMAL_HEIGHT)) {
            expandedStates.put(setting, !isExpanded);
            return true;
        }

        // Check option click if expanded
        if (isExpanded) {
            List<Mode<?>> modes = setting.getModes();
            double dropdownY = y + MINIMAL_HEIGHT + 2;

            for (int i = 0; i < modes.size() && i < MAX_VISIBLE_OPTIONS; i++) {
                double optionY = dropdownY + 2 + (i * OPTION_HEIGHT);

                if (mouseX >= x && mouseX <= x + width &&
                        mouseY >= optionY && mouseY <= optionY + OPTION_HEIGHT) {
                    setting.setValue(modes.get(i));
                    expandedStates.put(setting, false); // Collapse after selection
                    return true;
                }
            }
        }

        return false;
    }

    public double getExpandedHeight(ModeSetting setting) {
        Animation expandAnim = expandAnimations.get(setting);
        if (expandAnim == null) return MINIMAL_HEIGHT;

        double expandFactor = expandAnim.getAnimationFactor();
        if (expandFactor < 0.01) return MINIMAL_HEIGHT;

        List<Mode<?>> modes = setting.getModes();
        int visibleCount = Math.min(modes.size(), (int) MAX_VISIBLE_OPTIONS);
        double dropdownHeight = visibleCount * OPTION_HEIGHT + 4;

        return MINIMAL_HEIGHT + (dropdownHeight + 2) * expandFactor;
    }

    public boolean isExpanded(ModeSetting setting) {
        return expandedStates.getOrDefault(setting, false);
    }

    /**
     * Cleanup image resources
     */
    public static void cleanup() {
        if (dropdownIconHandle != null && dropdownIconHandle != 0) {
            Leapfrog.NANOVG.deleteImage(dropdownIconHandle);
            dropdownIconHandle = null;
        }
    }
}