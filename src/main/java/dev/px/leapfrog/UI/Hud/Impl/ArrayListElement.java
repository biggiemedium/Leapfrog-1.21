package dev.px.leapfrog.UI.Hud.Impl;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Element.ElementInterface(
        name = "ArrayList",
        description = "Clean module list display",
        x = 5,
        y = 5
)
public class ArrayListElement extends Element {

    // Core Settings
    private final ModeSetting sortMode = new ModeSetting("Sort Mode", this)
            .add(new SubMode("Length"), new SubMode("Alphabetical"))
            .setDefault("Length");

    private final ModeSetting animationType = new ModeSetting("Animation", this)
            .add(new SubMode("Move in"), new SubMode("Fade"))
            .setDefault("Move in");

    private final ModeSetting textShadow = new ModeSetting("Text Shadow", this)
            .add(new SubMode("None"), new SubMode("Black"), new SubMode("Colored"))
            .setDefault("Black");

    // MetaData Settings
    private final ModeSetting metaDataFormat = new ModeSetting("MetaData Format", this)
            .add(new SubMode("None"), new SubMode("Brackets"), new SubMode("Parentheses"))
            .setDefault("Brackets");

    // Visual Settings
    private final BooleanSetting background = new BooleanSetting("Background", this, true);
    private final BooleanSetting rainbow = new BooleanSetting("Rainbow", this, true);

    // Numerical Settings
    private final NumberSetting height = new NumberSetting("Height", this, 12, 9, 15, 0.5f);
    private final NumberSetting backgroundAlpha = new NumberSetting("Background Alpha", this, 25, 10, 80, 0,
            () -> !background.getValue()); // HideIf -> background = false
    private final NumberSetting colorSpeed = new NumberSetting("Color Speed", this, 2.0f, 0.5f, 10.0f, 0,
            () -> !rainbow.getValue()); // HideIf -> Rainbow = false
    private final NumberSetting animationSpeed = new NumberSetting("Animation Speed", this, 250, 100, 500, 0);

    // Text brightness boost when background is enabled
    private final NumberSetting textBrightnessFactor = new NumberSetting("Text Brightness", this, 0.65f, 0.5f, 0.9f, 2,
            () -> !background.getValue()); // HideIf -> background = false

    // Internal state
    private List<ModuleEntry> moduleEntries = new ArrayList<>();
    private long lastUpdateTime = 0;

    // Cache quadrant detection to avoid recalculating when position hasn't changed
    private Vec2d lastPosition = new Vec2d(0, 0);
    private QuadrantInfo cachedQuadrant = null;

    public ArrayListElement() {
        super();
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (!isToggled()) return;

        // Don't render during loading or if not in game
        if (mc.world == null || mc.player == null) return;

        // Update modules periodically
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime >= 100) {
            updateModuleList();
            lastUpdateTime = currentTime;
        }

        if (moduleEntries.isEmpty()) return;

        renderArrayList(matrices);
    }

    private void renderArrayList(MatrixStack matrices) {
        Vec2d pos = getPosition();

        // Update cached quadrant info if position changed
        if (!pos.equals(lastPosition)) {
            cachedQuadrant = calculateQuadrantInfo(pos);
            lastPosition = pos;
        }

        // Check if NanoVG is available through Leapfrog's manager
        boolean hasNanoVG = Leapfrog.NANOVG != null && Leapfrog.NANOVG.isInitialized();

        // Calculate all positions and prepare render data
        List<RenderData> renderData = new ArrayList<>();
        float totalHeight = 0;
        float maxWidth = 0;
        int visibleCount = 0;

        // Pre-calculate dimensions
        for (ModuleEntry entry : moduleEntries) {
            if (!entry.module.isToggled() && (entry.animation == null || entry.animation.getAnimationFactor() <= 0.01f)) {
                continue;
            }

            float alphaAnimation = entry.animation != null ? (float) entry.animation.getAnimationFactor() : 1.0f;
            if (alphaAnimation <= 0.01f) continue;

            String displayText = getDisplayText(entry.module);
            float textWidth = getTextWidth(displayText);
            float heightVal = height.getValue().floatValue();

            maxWidth = Math.max(maxWidth, textWidth);
            totalHeight += alphaAnimation * (heightVal + 1.5f);
            visibleCount++;
        }

        if (visibleCount == 0) return;

        // Calculate bounds based on layout
        float padding = 3.5f;
        float accentWidth = 2f;
        float totalWidth = maxWidth + (padding * 2) + accentWidth + 2;

        float boundsX, boundsY, boundsWidth, boundsHeight;

        if (cachedQuadrant.isRightSide) {
            boundsX = (float) pos.x - totalWidth;
            boundsWidth = totalWidth;
        } else {
            boundsX = (float) pos.x;
            boundsWidth = totalWidth;
        }

        if (cachedQuadrant.isBottomSide) {
            boundsY = (float) pos.y - totalHeight;
            boundsHeight = totalHeight;
        } else {
            boundsY = (float) pos.y;
            boundsHeight = totalHeight;
        }

        // Calculate starting positions
        float startY;
        float yOffset = 0;

        if (cachedQuadrant.isBottomSide) {
            startY = boundsY;
        } else {
            startY = (float) pos.y;
        }

        visibleCount = 0;
        for (ModuleEntry entry : moduleEntries) {
            if (!entry.module.isToggled() && (entry.animation == null || entry.animation.getAnimationFactor() <= 0.01f)) {
                continue;
            }

            float alphaAnimation = entry.animation != null ? (float) entry.animation.getAnimationFactor() : 1.0f;
            if (alphaAnimation <= 0.01f) continue;

            String displayText = getDisplayText(entry.module);
            float textWidth = getTextWidth(displayText);
            float heightVal = height.getValue().floatValue();

            float x;
            if (cachedQuadrant.isRightSide) {
                x = (float) pos.x - textWidth - padding - accentWidth - 2;
            } else {
                x = boundsX + padding + accentWidth + 2;
            }

            float y = startY + yOffset;

            // Apply slide animation
            if (animationType.getValue().getName().equals("Move in") && entry.animation != null) {
                float slideOffset = (1.0f - alphaAnimation) * 50;
                if (cachedQuadrant.isRightSide) {
                    x += slideOffset;
                } else {
                    x -= slideOffset;
                }
            }

            // Get color and apply brightness enhancement if background is enabled
            Color textColor = getModuleColor(visibleCount);
            Color finalTextColor = enhanceTextForBackground(textColor, alphaAnimation);

            renderData.add(new RenderData(entry.module, displayText, x, y, textWidth, heightVal, finalTextColor, visibleCount, alphaAnimation));

            yOffset += alphaAnimation * (heightVal + 1.5f);
            visibleCount++;
        }

        // Render backgrounds first (if enabled)
        if (hasNanoVG && background.getValue()) {
            for (RenderData data : renderData) {
                renderModuleBackground(data);
            }
        }

        // Render side accents
        if (hasNanoVG) {
            for (RenderData data : renderData) {
                renderSideAccent(data);
            }
        }

        // Render text last - this ensures text appears over backgrounds
        for (RenderData data : renderData) {
            renderModuleText(matrices, data);
        }

        setSize(new Vec2d(boundsWidth, boundsHeight));
    }

    /**
     * Enhance text colors when background is enabled using ColorUtil.brighter()
     */
    private Color enhanceTextForBackground(Color originalColor, float alphaAnimation) {
        int finalAlpha = (int)(255 * alphaAnimation);

        if (!background.getValue()) {
            // No background, return original color
            return ColorUtil.adjustColorAlpha(originalColor, finalAlpha);
        }

        // Background is enabled, use ColorUtil.brighter() to enhance visibility
        float brightnessFactor = textBrightnessFactor.getValue().floatValue();
        Color brightenedColor = ColorUtil.brighter(originalColor, brightnessFactor);

        return ColorUtil.adjustColorAlpha(brightenedColor, finalAlpha);
    }

    private String getDisplayText(Module module) {
        String baseName = module.getName();
        String metadata = module.getMetaData();

        if (metadata == null || metadata.trim().isEmpty()) {
            return baseName;
        }

        String formatMode = metaDataFormat.getValue().getName();
        switch (formatMode) {
            case "Brackets":
                return baseName + " [" + metadata + "]";
            case "Parentheses":
                return baseName + " (" + metadata + ")";
            case "None":
                return baseName + " " + metadata;
            default:
                return baseName + " [" + metadata + "]";
        }
    }

    private QuadrantInfo calculateQuadrantInfo(Vec2d pos) {
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        boolean isRightSide = pos.x > screenWidth / 2.0f;
        boolean isBottomSide = pos.y > screenHeight / 2.0f;

        return new QuadrantInfo(isRightSide, isBottomSide);
    }

    private void renderModuleBackground(RenderData data) {
        // Use more subtle background when we're brightening text
        float bgAlpha = (backgroundAlpha.getValue().floatValue() / 255.0f) * data.alpha * 0.6f;
        Color bgColor = new Color(0, 0, 0, Math.max(0, Math.min(255, (int)(bgAlpha * 255))));

        float padding = 3.5f;
        float accentWidth = 2f;
        float bgX, bgWidth;

        if (cachedQuadrant.isRightSide) {
            bgX = data.x - padding;
            bgWidth = data.textWidth + (padding * 2) + accentWidth + 2;
        } else {
            bgX = data.x - padding - accentWidth - 2;
            bgWidth = data.textWidth + (padding * 2) + accentWidth + 2;
        }

        Leapfrog.NANOVG.drawRoundedRect(
                bgX,
                data.y - 0.5f,
                bgWidth,
                data.height + 1,
                3,
                bgColor
        );
    }

    private void renderSideAccent(RenderData data) {
        // Accent uses the enhanced color for consistency
        Color accentColor = ColorUtil.adjustColorAlpha(data.color, data.color.getAlpha());

        float accentX;
        if (cachedQuadrant.isRightSide) {
            accentX = data.x + data.textWidth + 3.5f;
        } else {
            accentX = data.x - 7.5f;
        }

        Leapfrog.NANOVG.drawRoundedRect(
                accentX,
                data.y - 0.5f,
                2,
                data.height + 1,
                1,
                accentColor
        );
    }

    private void renderModuleText(MatrixStack matrices, RenderData data) {
        String shadowMode = textShadow.getValue().getName();
        float textY = data.y + (data.height / 2) - (getTextHeight(data.text) / 2) + 1;

        // Save current render state
        RenderSystem.enableBlend();

        // Use a custom blend mode that prevents darkening over backgrounds
        if (background.getValue()) {
            // This blend mode will make text "pop" over backgrounds without darkening
            RenderSystem.blendFuncSeparate(
                    GlStateManager.SrcFactor.SRC_ALPHA,
                    GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SrcFactor.ONE,
                    GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA
            );
        }

        // Check if module has metadata to render separately
        String metadata = data.module.getMetaData();
        boolean hasMetadata = metadata != null && !metadata.trim().isEmpty();

        if (hasMetadata) {
            String moduleName = data.module.getName();
            String formattedMetadata = getFormattedMetadata(metadata);
            float moduleNameWidth = getTextWidth(moduleName);

            // Render shadows with very light opacity when backgrounds are enabled
            if (!shadowMode.equals("None")) {
                renderTextShadow(matrices, moduleName, data.x, textY, shadowMode, data.color);
            }

            // Render main module name text
            FontUtil.regular16.drawString(matrices, moduleName, data.x, textY, data.color.getRGB());

            // Create metadata color
            Color baseMetadataColor = new Color(255, 255, 255, data.color.getAlpha());
            float metadataX = data.x + moduleNameWidth + getTextWidth(" ");

            if (!shadowMode.equals("None")) {
                renderTextShadow(matrices, formattedMetadata, metadataX, textY, shadowMode, baseMetadataColor);
            }

            FontUtil.regular16.drawString(matrices, formattedMetadata, metadataX, textY, baseMetadataColor.getRGB());
        } else {
            if (!shadowMode.equals("None")) {
                renderTextShadow(matrices, data.text, data.x, textY, shadowMode, data.color);
            }

            FontUtil.regular16.drawString(matrices, data.text, data.x, textY, data.color.getRGB());
        }

        // Restore default blending
        RenderSystem.defaultBlendFunc();
    }

    private String getFormattedMetadata(String metadata) {
        String formatMode = metaDataFormat.getValue().getName();
        switch (formatMode) {
            case "Brackets":
                return "[" + metadata + "]";
            case "Parentheses":
                return "(" + metadata + ")";
            case "None":
                return metadata;
            default:
                return "[" + metadata + "]";
        }
    }

    private void renderTextShadow(MatrixStack matrices, String text, float x, float y, String shadowMode, Color textColor) {
        if (!background.getValue()) {
            // Normal shadows when no background
            switch (shadowMode) {
                case "Black":
                    Color blackShadow = ColorUtil.applyOpacity(Color.BLACK, 0.25f);
                    blackShadow = ColorUtil.adjustColorAlpha(blackShadow, (int)(textColor.getAlpha() * 0.25f));
                    FontUtil.regular16.drawString(matrices, text, x + 0.5f, y + 0.5f, blackShadow.getRGB());
                    break;

                case "Colored":
                    Color shadowColor = ColorUtil.darker(textColor, 0.2f);
                    shadowColor = ColorUtil.applyOpacity(shadowColor, 0.2f);
                    FontUtil.regular16.drawString(matrices, text, x + 0.5f, y + 0.5f, shadowColor.getRGB());
                    break;
            }
        } else {
            // Minimal shadows when background is present to keep text crisp
            switch (shadowMode) {
                case "Black":
                    Color blackShadow = ColorUtil.applyOpacity(Color.BLACK, 0.05f);
                    blackShadow = ColorUtil.adjustColorAlpha(blackShadow, (int)(textColor.getAlpha() * 0.05f));
                    FontUtil.regular16.drawString(matrices, text, x + 0.5f, y + 0.5f, blackShadow.getRGB());
                    break;

                case "Colored":
                    Color shadowColor = ColorUtil.darker(textColor, 0.1f);
                    shadowColor = ColorUtil.applyOpacity(shadowColor, 0.05f);
                    FontUtil.regular16.drawString(matrices, text, x + 0.5f, y + 0.5f, shadowColor.getRGB());
                    break;
            }
        }
    }

    // Override getTextWidth and getTextHeight to use FontUtil directly for consistency
    @Override
    protected float getTextWidth(String text) {
        return FontUtil.regular16.getStringWidth(text);
    }

    @Override
    protected float getTextHeight(String text) {
        return FontUtil.regular16.getFontHeight(text);
    }

    private void updateModuleList() {
        List<Module> allModules = new ArrayList<>();

        for (Module module : Leapfrog.MODULE) {
            if ((module.isToggled() || hasExistingEntry(module)) && !module.getDrawn().getValue()) {
                allModules.add(module);
            }
        }

        updateModuleEntries(allModules);
    }

    private boolean hasExistingEntry(Module module) {
        return moduleEntries.stream().anyMatch(entry -> entry.module == module);
    }

    private void updateModuleEntries(List<Module> modules) {
        // Add new modules
        for (Module module : modules) {
            if (moduleEntries.stream().noneMatch(entry -> entry.module == module)) {
                ModuleEntry entry = new ModuleEntry(module);
                entry.animation = new Animation(
                        () -> animationSpeed.getValue().floatValue(),
                        module.isToggled(),
                        Easing.CUBIC_OUT
                );
                moduleEntries.add(entry);
            }
        }

        // Update existing entries and remove finished ones
        moduleEntries.removeIf(entry -> {
            Module module = entry.module;

            if (entry.animation != null && entry.animation.getState() != module.isToggled()) {
                entry.animation.setState(module.isToggled());
            }

            return (!module.isToggled() && (entry.animation == null || entry.animation.getAnimationFactor() <= 0.01f))
                    || module.getDrawn().getValue();
        });

        if (cachedQuadrant == null) {
            cachedQuadrant = calculateQuadrantInfo(getPosition());
        }

        // Sorting logic
        Comparator<ModuleEntry> baseComparator;
        if (sortMode.getValue().getName().equals("Length")) {
            baseComparator = Comparator.<ModuleEntry>comparingDouble(e -> getTextWidth(getDisplayText(e.module)));
        } else {
            baseComparator = Comparator.comparing(e -> e.module.getName());
        }

        if (cachedQuadrant.isBottomSide) {
            if (sortMode.getValue().getName().equals("Length")) {
                moduleEntries.sort(baseComparator);
            } else {
                moduleEntries.sort(baseComparator.reversed());
            }
        } else {
            if (sortMode.getValue().getName().equals("Length")) {
                moduleEntries.sort(baseComparator.reversed());
            } else {
                moduleEntries.sort(baseComparator);
            }
        }
    }

    private Color getModuleColor(int index) {
        if (rainbow.getValue()) {
            // Use ColorUtil.rainbow for consistent rainbow implementation
            int speed = (int)(100 / colorSpeed.getValue().floatValue()); // Convert to speed format
            return ColorUtil.rainbow(speed, index * 15, 0.85f, 1.0f, 1.0f);
        } else {
            // Use your existing client color system
            try {
                return ColorUtil.getClientColor(index * 20, 255);
            } catch (Exception e) {
                // Fallback using ColorUtil.interpolateColorsBackAndForth
                Color color1 = new Color(70, 130, 255);
                Color color2 = new Color(120, 255, 255);
                return ColorUtil.interpolateColorsBackAndForth(15, index, color1, color2, false);
            }
        }
    }

    // Helper classes remain the same
    private static class ModuleEntry {
        final Module module;
        Animation animation;

        ModuleEntry(Module module) {
            this.module = module;
        }
    }

    private static class RenderData {
        final Module module;
        final String text;
        final float x, y, textWidth, height, alpha;
        final Color color;
        final int index;

        RenderData(Module module, String text, float x, float y, float textWidth, float height, Color color, int index, float alpha) {
            this.module = module;
            this.text = text;
            this.x = x;
            this.y = y;
            this.textWidth = textWidth;
            this.height = height;
            this.color = color;
            this.index = index;
            this.alpha = alpha;
        }
    }

    private static class QuadrantInfo {
        final boolean isRightSide;
        final boolean isBottomSide;

        QuadrantInfo(boolean isRightSide, boolean isBottomSide) {
            this.isRightSide = isRightSide;
            this.isBottomSide = isBottomSide;
        }
    }
}