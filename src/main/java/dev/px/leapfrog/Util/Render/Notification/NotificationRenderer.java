package dev.px.leapfrog.  Util.  Render.  Notification;

import dev.px.leapfrog.  Leapfrog;
import dev.px.leapfrog. Manager.  Visuals. NanoVGManager;
import dev.px.leapfrog.Util.  Constructors.  Notificiation.  Impl.*;
import dev.px.leapfrog.Util. Constructors. Notificiation. Notification;
import dev.px.leapfrog.Util.Global;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.awt.Color;

/**
 * Handles rendering of all notification types using NanoVG
 * Minimalist, compact design with smooth animations
 */
public class NotificationRenderer implements Global {

    private final NanoVGManager nvg;

    private static final float DROPDOWN_CORNER_RADIUS = 3.2f;
    private static final float DROPDOWN_SHADOW_BLUR = 11.2f;
    private static final float DROPDOWN_PADDING_X = 9.6f;
    private static final float DROPDOWN_PADDING_Y = 5.6f;
    private static final float DROPDOWN_TEXT_SIZE = 10f;

    private static final Color DROPDOWN_BG_TOP = new Color(28, 28, 32, 180);
    private static final Color DROPDOWN_BG_BOTTOM = new Color(22, 22, 26, 180);
    private static final Color DROPDOWN_SHADOW = new Color(0, 0, 0, 60);
    private static final Color DROPDOWN_BORDER = new Color(255, 255, 255, 18);

    private static final Color DROPDOWN_TEXT_COLOR = new Color(245, 245, 250, 255);

    private static final float SIDE_CORNER_RADIUS = 3.2f;
    private static final float SIDE_SHADOW_BLUR = 11.2f;
    private static final float SIDE_PADDING_X = 9.6f;
    private static final float SIDE_PADDING_Y = 6.4f;
    private static final float SIDE_TITLE_SIZE = 9.2f;
    private static final float SIDE_TEXT_SIZE = 7.6f;
    private static final float SIDE_LINE_SPACING = 2.4f;
    private static final float SIDE_MIN_WIDTH = 144.0f;
    private static final float SIDE_PROGRESS_HEIGHT = 2.0f;

    private static final Color SIDE_BG_TOP = new Color(32, 34, 38, 245);
    private static final Color SIDE_BG_BOTTOM = new Color(24, 26, 30, 245);
    private static final Color SIDE_SHADOW = new Color(0, 0, 0, 100);
    private static final Color SIDE_BORDER = new Color(255, 255, 255, 35);
    private static final Color SIDE_ACCENT = new Color(88, 166, 255, 255);
    private static final Color SIDE_TITLE_COLOR = new Color(255, 255, 255, 255);
    private static final Color SIDE_TEXT_COLOR = new Color(180, 185, 195, 255);
    private static final Color SIDE_PROGRESS_BG = new Color(40, 42, 46, 180);
    private static final Color SIDE_PROGRESS_FILL = new Color(88, 166, 255, 220);

    public NotificationRenderer(NanoVGManager nvg) {
        this.nvg = nvg;
    }

    public NanoVGManager getNanoVGManager() {
        return nvg;
    }

    /**
     * Render a minimalist dropdown notification (text only, centered, dynamic size)
     */
    public void renderDropdown(DropdownNotification notification) {
        float alpha = notification.getDisplayProgress();

        nvg.saveState();

        long vg = nvg.getContext();

        // Measure text to calculate box size
        NanoVG.nvgFontSize(vg, DROPDOWN_TEXT_SIZE);
        NanoVG.nvgFontFace(vg, "default");

        float textWidth = nvg.getTextWidth(notification.getText(), DROPDOWN_TEXT_SIZE);

        // Calculate dynamic box dimensions based on text
        float boxWidth = textWidth + (DROPDOWN_PADDING_X * 2);
        float boxHeight = DROPDOWN_TEXT_SIZE + (DROPDOWN_PADDING_Y * 2);

        // Get screen width for centering
        int screenWidth = mc.getWindow().getScaledWidth();

        // Center the notification horizontally
        float x = (screenWidth - boxWidth) / 2f;
        float y = notification.getCurrentY();

        // Apply global alpha for fade effect
        Color bgTopColor = applyAlpha(DROPDOWN_BG_TOP, alpha);
        Color bgBottomColor = applyAlpha(DROPDOWN_BG_BOTTOM, alpha);
        Color shadowColor = applyAlpha(DROPDOWN_SHADOW, alpha);
        Color borderColor = applyAlpha(DROPDOWN_BORDER, alpha);
        Color textColor = applyAlpha(DROPDOWN_TEXT_COLOR, alpha);

        // Draw shadow
        drawRoundedShadow(vg, x, y + 1f, boxWidth, boxHeight,
                DROPDOWN_CORNER_RADIUS, DROPDOWN_SHADOW_BLUR, shadowColor);

        // Draw main background with subtle gradient.json + rounded corners
        drawRoundedGradient(vg, x, y, boxWidth, boxHeight,
                DROPDOWN_CORNER_RADIUS, bgTopColor, bgBottomColor);

        // Draw subtle border for definition
        nvg.drawRoundedRectOutline(x, y, boxWidth, boxHeight, DROPDOWN_CORNER_RADIUS,
                borderColor, 0.4f);  // Thinner border (20% smaller)

        // Center text both horizontally and vertically
        float textX = x + boxWidth / 2f;
        float textY = y + boxHeight / 2f;

        // Draw centered text
        NanoVG. nvgFontSize(vg, DROPDOWN_TEXT_SIZE);
        NanoVG.nvgFontFace(vg, "default");
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.mallocStack(stack);
            nvgColor.r(textColor.getRed() / 255f);
            nvgColor.g(textColor.getGreen() / 255f);
            nvgColor.b(textColor.getBlue() / 255f);
            nvgColor.a(textColor.getAlpha() / 255f);

            NanoVG.nvgFillColor(vg, nvgColor);
            NanoVG.nvgText(vg, textX, textY, notification.getText());
        }

        // Reset text alignment
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);

        nvg.restoreState();
    }

    /**
     * Draws a rounded rectangle with vertical gradient.json
     * This fixes the issue where gradient.json rect wasn't rounded
     */
    private void drawRoundedGradient(long vg, float x, float y, float width, float height,
                                     float radius, Color topColor, Color bottomColor) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            // Begin rounded rectangle path
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRect(vg, x, y, width, height, radius);

            // Create vertical gradient.json paint
            NVGColor top = NVGColor.mallocStack(stack);
            top.r(topColor.getRed() / 255f);
            top.g(topColor.getGreen() / 255f);
            top.b(topColor. getBlue() / 255f);
            top.a(topColor.getAlpha() / 255f);

            NVGColor bottom = NVGColor. mallocStack(stack);
            bottom.r(bottomColor.getRed() / 255f);
            bottom.g(bottomColor. getGreen() / 255f);
            bottom.b(bottomColor.getBlue() / 255f);
            bottom.a(bottomColor.getAlpha() / 255f);

            NVGPaint paint = NVGPaint.mallocStack(stack);
            NanoVG.nvgLinearGradient(vg, x, y, x, y + height, top, bottom, paint);

            NanoVG.nvgFillPaint(vg, paint);
            NanoVG.nvgFill(vg);
        }
    }

    /**
     * Draws a soft shadow behind a rounded rectangle
     */
    private void drawRoundedShadow(long vg, float x, float y, float width, float height,
                                   float radius, float blur, Color shadowColor) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRect(vg, x - 2, y - 2, width + 4, height + 4, radius);

            NVGColor shadow = NVGColor. mallocStack(stack);
            shadow. r(shadowColor.getRed() / 255f);
            shadow.g(shadowColor.getGreen() / 255f);
            shadow.b(shadowColor. getBlue() / 255f);
            shadow.a(shadowColor.getAlpha() / 255f);

            NVGColor transparent = NVGColor.mallocStack(stack);
            transparent.r(shadow.r());
            transparent.g(shadow.g());
            transparent.b(shadow.b());
            transparent.a(0f);

            NVGPaint shadowPaint = NVGPaint.mallocStack(stack);
            NanoVG.nvgBoxGradient(vg, x, y, width, height, radius, blur, shadow, transparent, shadowPaint);

            NanoVG.nvgFillPaint(vg, shadowPaint);
            NanoVG.nvgFill(vg);
        }
    }

    /**
     * Render a minimalist side notification (slides in from bottom-right)
     */
    public void renderSide(SideNotification notification) {
        float alpha = notification.getDisplayProgress();

        nvg.saveState();

        long vg = nvg.getContext();

        // Measure text to calculate box size
        NanoVG.nvgFontSize(vg, SIDE_TITLE_SIZE);
        NanoVG.nvgFontFace(vg, "default");
        float titleWidth = nvg.getTextWidth(notification.getTitle(), SIDE_TITLE_SIZE);

        NanoVG.nvgFontSize(vg, SIDE_TEXT_SIZE);
        float textWidth = nvg.getTextWidth(notification.getText(), SIDE_TEXT_SIZE);

        // Calculate dynamic box dimensions with minimum width
        float maxTextWidth = Math.max(titleWidth, textWidth);
        float boxWidth = Math.max(SIDE_MIN_WIDTH, maxTextWidth + (SIDE_PADDING_X * 2));
        float boxHeight = SIDE_TITLE_SIZE + SIDE_LINE_SPACING + SIDE_TEXT_SIZE + (SIDE_PADDING_Y * 2) + SIDE_PROGRESS_HEIGHT + 4;

        // Position from the bottom-right side
        float x = notification.getCurrentX();
        float y = notification.getCurrentY();

        // Apply global alpha for fade effect
        Color bgTopColor = applyAlpha(SIDE_BG_TOP, alpha);
        Color bgBottomColor = applyAlpha(SIDE_BG_BOTTOM, alpha);
        Color shadowColor = applyAlpha(SIDE_SHADOW, alpha);
        Color borderColor = applyAlpha(SIDE_BORDER, alpha);
        Color accentColor = applyAlpha(SIDE_ACCENT, alpha);
        Color titleColor = applyAlpha(SIDE_TITLE_COLOR, alpha);
        Color textColor = applyAlpha(SIDE_TEXT_COLOR, alpha);
        Color progressBgColor = applyAlpha(SIDE_PROGRESS_BG, alpha);
        Color progressFillColor = applyAlpha(SIDE_PROGRESS_FILL, alpha);

        // Draw shadow with slight offset for depth
        drawRoundedShadow(vg, x + 1f, y + 2f, boxWidth, boxHeight,
                SIDE_CORNER_RADIUS, SIDE_SHADOW_BLUR, shadowColor);

        // Draw main background with subtle gradient.json + rounded corners
        drawRoundedGradient(vg, x, y, boxWidth, boxHeight,
                SIDE_CORNER_RADIUS, bgTopColor, bgBottomColor);

        // Draw accent line on the left side - only left corners rounded
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgAccent = NVGColor.mallocStack(stack);
            nvgAccent. r(accentColor.getRed() / 255f);
            nvgAccent. g(accentColor.getGreen() / 255f);
            nvgAccent.b(accentColor.getBlue() / 255f);
            nvgAccent.a(accentColor.getAlpha() / 255f);

            // Create custom path with only left corners rounded
            float accentWidth = 3f;
            float radius = SIDE_CORNER_RADIUS;

            NanoVG.nvgBeginPath(vg);

            // Start at top-left, move clockwise
            NanoVG. nvgMoveTo(vg, x + radius, y);
            NanoVG.nvgLineTo(vg, x + accentWidth, y); // Top edge
            NanoVG.nvgLineTo(vg, x + accentWidth, y + boxHeight); // Right edge (straight)
            NanoVG.nvgLineTo(vg, x + radius, y + boxHeight); // Bottom edge

            // Bottom-left corner (rounded)
            NanoVG.nvgArc(vg, x + radius, y + boxHeight - radius, radius,
                    (float)Math.PI / 2, (float)Math.PI, NanoVG.NVG_CW);

            // Left edge
            NanoVG.nvgLineTo(vg, x, y + radius);

            // Top-left corner (rounded)
            NanoVG.nvgArc(vg, x + radius, y + radius, radius,
                    (float)Math.PI, (float)Math.PI * 1.5f, NanoVG.NVG_CW);

            NanoVG.nvgClosePath(vg);
            NanoVG.nvgFillColor(vg, nvgAccent);
            NanoVG.nvgFill(vg);
        }

        // Draw subtle border for definition
        nvg.drawRoundedRectOutline(x, y, boxWidth, boxHeight, SIDE_CORNER_RADIUS,
                borderColor, 0.5f);

        // Draw title (left-aligned with proper baseline)
        float titleX = x + SIDE_PADDING_X + 3; // Offset from accent line
        float titleY = y + SIDE_PADDING_Y;

        NanoVG.nvgFontSize(vg, SIDE_TITLE_SIZE);
        NanoVG.nvgFontFace(vg, "default");
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgTitleColor = NVGColor. mallocStack(stack);
            nvgTitleColor.r(titleColor.getRed() / 255f);
            nvgTitleColor.g(titleColor.getGreen() / 255f);
            nvgTitleColor.b(titleColor.getBlue() / 255f);
            nvgTitleColor. a(titleColor.getAlpha() / 255f);

            NanoVG.nvgFillColor(vg, nvgTitleColor);
            NanoVG.nvgText(vg, titleX, titleY, notification.getTitle());
        }

        // Draw text (left-aligned, below title with proper spacing)
        float textX = x + SIDE_PADDING_X + 3;
        float textY = titleY + SIDE_TITLE_SIZE + SIDE_LINE_SPACING;

        NanoVG.nvgFontSize(vg, SIDE_TEXT_SIZE);
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG. NVG_ALIGN_TOP);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgTextColor = NVGColor.mallocStack(stack);
            nvgTextColor.r(textColor.getRed() / 255f);
            nvgTextColor. g(textColor.getGreen() / 255f);
            nvgTextColor.b(textColor.getBlue() / 255f);
            nvgTextColor.a(textColor.getAlpha() / 255f);

            NanoVG.nvgFillColor(vg, nvgTextColor);
            NanoVG.nvgText(vg, textX, textY, notification.getText());
        }

        // Calculate time progress (1. 0 = just created, 0.0 = about to expire)
        float timeProgress = 1.0f;
        if (notification.getDuration() > 0) {
            long elapsed = System.currentTimeMillis() - notification.getCreationTime();
            timeProgress = 1.0f - ((float) elapsed / (float) notification.getDuration());
            timeProgress = Math.max(0.0f, Math. min(1.0f, timeProgress));
        }

        // Draw progress bar at the bottom
        float progressY = y + boxHeight - SIDE_PROGRESS_HEIGHT - 2;
        float progressX = x + 4;
        float progressWidth = boxWidth - 8;

        // Background of progress bar
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.mallocStack(stack);
            bgColor.r(progressBgColor.getRed() / 255f);
            bgColor.g(progressBgColor.getGreen() / 255f);
            bgColor.b(progressBgColor.getBlue() / 255f);
            bgColor.a(progressBgColor.getAlpha() / 255f);

            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRect(vg, progressX, progressY, progressWidth, SIDE_PROGRESS_HEIGHT, 1.5f);
            NanoVG.nvgFillColor(vg, bgColor);
            NanoVG.nvgFill(vg);
        }

        // Filled portion of progress bar (same blue as accent)
        if (timeProgress > 0.0f) {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor fillColor = NVGColor.mallocStack(stack);
                fillColor. r(progressFillColor.getRed() / 255f);
                fillColor.g(progressFillColor. getGreen() / 255f);
                fillColor.b(progressFillColor.getBlue() / 255f);
                fillColor.a(progressFillColor.getAlpha() / 255f);

                NanoVG.nvgBeginPath(vg);
                NanoVG.nvgRoundedRect(vg, progressX, progressY,
                        progressWidth * timeProgress, SIDE_PROGRESS_HEIGHT, 1.5f);
                NanoVG. nvgFillColor(vg, fillColor);
                NanoVG.nvgFill(vg);
            }
        }

        // Reset text alignment
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);

        nvg.restoreState();
    }

    /**
     * Render a system tray notification
     */
    public void renderSystemTray(SystemTrayNotification notification) {
        // TODO: Implement minimalist system tray notification rendering
    }

    /**
     * Apply alpha multiplier to a color
     */
    private Color applyAlpha(Color color, float alphaMultiplier) {
        int newAlpha = (int) (color.getAlpha() * alphaMultiplier);
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                Math.max(0, Math.min(255, newAlpha)));
    }
}