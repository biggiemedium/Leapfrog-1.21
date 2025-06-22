package dev.px.leapfrog.UI.Hud.Impl;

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
    private final NumberSetting backgroundAlpha = new NumberSetting("Background Alpha", this, 25, 10, 80, 1,
            () -> !background.getValue());
    private final NumberSetting colorSpeed = new NumberSetting("Color Speed", this, 2.0f, 0.5f, 10.0f, 0.1f);
    private final NumberSetting animationSpeed = new NumberSetting("Animation Speed", this, 250, 100, 500, 1);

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
            // Right side: bounds extend left from anchor point
            boundsX = (float) pos.x - totalWidth;
            boundsWidth = totalWidth;
        } else {
            // Left side: bounds extend right from anchor point
            boundsX = (float) pos.x;
            boundsWidth = totalWidth;
        }

        if (cachedQuadrant.isBottomSide) {
            // Bottom side: bounds extend up from anchor point
            boundsY = (float) pos.y - totalHeight;
            boundsHeight = totalHeight;
        } else {
            // Top side: bounds extend down from anchor point
            boundsY = (float) pos.y;
            boundsHeight = totalHeight;
        }

        // Calculate starting positions - THIS IS THE KEY CHANGE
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

            // FIXED: Calculate X position based on alignment
            float x;
            if (cachedQuadrant.isRightSide) {
                // Right side: text is right-aligned from the anchor point
                x = (float) pos.x - textWidth - padding - accentWidth - 2;
            } else {
                // Left side: text starts after padding and accent
                x = boundsX + padding + accentWidth + 2;
            }

            float y = startY + yOffset;

            // Apply slide animation
            if (animationType.getValue().getName().equals("Move in") && entry.animation != null) {
                float slideOffset = (1.0f - alphaAnimation) * 50;
                if (cachedQuadrant.isRightSide) {
                    x += slideOffset; // Slide from right
                } else {
                    x -= slideOffset; // Slide from left
                }
            }

            // Get color with improved rainbow
            Color textColor = getModuleColor(visibleCount);
            Color finalTextColor = new Color(
                    textColor.getRed(),
                    textColor.getGreen(),
                    textColor.getBlue(),
                    (int)(255 * alphaAnimation)
            );

            renderData.add(new RenderData(entry.module, displayText, x, y, textWidth, heightVal, finalTextColor, visibleCount, alphaAnimation));

            yOffset += alphaAnimation * (heightVal + 1.5f);
            visibleCount++;
        }

        // Render individual rounded rectangles for backgrounds
        if (hasNanoVG && background.getValue()) {
            for (RenderData data : renderData) {
                renderModuleBackground(data);
            }
        }

        // Render side accents (always enabled now)
        if (hasNanoVG) {
            for (RenderData data : renderData) {
                renderSideAccent(data);
            }
        }

        // Render text last using immediate mode font renderer
        for (RenderData data : renderData) {
            renderModuleText(matrices, data);
        }

        // Update element size with correct bounds
        setSize(new Vec2d(boundsWidth, boundsHeight));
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
        // Use extremely subtle background to avoid text darkening
        float bgAlpha = (backgroundAlpha.getValue().floatValue() / 255.0f) * data.alpha;
        Color bgColor = new Color(0, 0, 0, Math.max(0, Math.min(255, (int)(bgAlpha * 255))));

        // FIXED: Background positioning for proper alignment
        float padding = 3.5f;
        float accentWidth = 2f;
        float bgX, bgWidth;

        if (cachedQuadrant.isRightSide) {
            // Right side: background covers text + padding + accent space
            bgX = data.x - padding;
            bgWidth = data.textWidth + (padding * 2) + accentWidth + 2;
        } else {
            // Left side: background starts from accent area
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
        // Use the exact same color as text for perfect accent matching
        Color accentColor = new Color(
                data.color.getRed(),
                data.color.getGreen(),
                data.color.getBlue(),
                data.color.getAlpha()
        );

        float accentX;
        if (cachedQuadrant.isRightSide) {
            // Right side - accent bar goes on the right edge (after text + padding)
            accentX = data.x + data.textWidth + 3.5f;
        } else {
            // Left side - accent bar goes on the left edge (before text)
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

        // Check if module has metadata to render separately
        String metadata = data.module.getMetaData();
        boolean hasMetadata = metadata != null && !metadata.trim().isEmpty();

        if (hasMetadata) {
            // Render module name and metadata separately with different colors
            String moduleName = data.module.getName();
            String formattedMetadata = getFormattedMetadata(metadata);

            float moduleNameWidth = getTextWidth(moduleName);

            // Render shadow for module name first (if enabled)
            renderTextShadow(matrices, moduleName, data.x, textY, shadowMode, data.color);

            // Render main module name text with client colors
            renderText(matrices, moduleName, data.x, textY, data.color.getRGB());

            // Create solid color for metadata (white with same alpha as module name)
            Color metadataColor = new Color(255, 255, 255, data.color.getAlpha());

            // Calculate metadata position (after module name + space)
            float metadataX = data.x + moduleNameWidth + getTextWidth(" ");

            // Render shadow for metadata (if enabled)
            renderTextShadow(matrices, formattedMetadata, metadataX, textY, shadowMode, metadataColor);

            // Render metadata text in solid white
            renderText(matrices, formattedMetadata, metadataX, textY, metadataColor.getRGB());
        } else {
            // No metadata, render normally
            renderTextShadow(matrices, data.text, data.x, textY, shadowMode, data.color);
            renderText(matrices, data.text, data.x, textY, data.color.getRGB());
        }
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
        switch (shadowMode) {
            case "Black":
                // Very subtle black shadow to avoid interfering with background
                Color blackShadow = new Color(0, 0, 0, Math.min(255, (int)(textColor.getAlpha() * 0.3f)));
                renderText(matrices, text, x + 0.5f, y + 0.5f, blackShadow.getRGB());
                break;

            case "Colored":
                // Darker version of text color
                Color shadowColor = new Color(
                        Math.max(0, (int)(textColor.getRed() * 0.2f)),
                        Math.max(0, (int)(textColor.getGreen() * 0.2f)),
                        Math.max(0, (int)(textColor.getBlue() * 0.2f)),
                        Math.min(255, (int)(textColor.getAlpha() * 0.3f))
                );
                renderText(matrices, text, x + 0.5f, y + 0.5f, shadowColor.getRGB());
                break;
        }
    }

    private void updateModuleList() {
        List<Module> allModules = new ArrayList<>();

        // Get all enabled modules or modules with existing animations
        // BUT ONLY if they should NOT be drawn (drawn setting is false)
        for (Module module : Leapfrog.MODULE) {
            if ((module.isToggled() || hasExistingEntry(module)) && !module.getDrawn().getValue()) {
                allModules.add(module);
            }
        }

        // Update entries (sorting will happen in updateModuleEntries)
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

            // Update animation state
            if (entry.animation != null && entry.animation.getState() != module.isToggled()) {
                entry.animation.setState(module.isToggled());
            }

            // Remove if animation finished and module disabled OR if drawn setting is true
            return (!module.isToggled() && (entry.animation == null || entry.animation.getAnimationFactor() <= 0.01f))
                    || module.getDrawn().getValue();
        });

        // Use cached quadrant info for consistent sorting
        if (cachedQuadrant == null) {
            cachedQuadrant = calculateQuadrantInfo(getPosition());
        }

        // Determine sorting based on sort mode
        Comparator<ModuleEntry> baseComparator;
        if (sortMode.getValue().getName().equals("Length")) {
            // Sort by text width (length) - now includes metadata
            baseComparator = Comparator.<ModuleEntry>comparingDouble(e -> getTextWidth(getDisplayText(e.module)));
        } else {
            // Sort alphabetically
            baseComparator = Comparator.comparing(e -> e.module.getName());
        }

        // Apply quadrant-specific sorting logic to entries
        if (cachedQuadrant.isBottomSide) {
            // Bottom quadrants: reverse the order
            if (sortMode.getValue().getName().equals("Length")) {
                // For length: shortest first (so longest ends up at bottom)
                moduleEntries.sort(baseComparator);
            } else {
                // For alphabetical: Z to A (so A ends up at bottom)
                moduleEntries.sort(baseComparator.reversed());
            }
        } else {
            // Top quadrants: normal order
            if (sortMode.getValue().getName().equals("Length")) {
                // For length: longest first (appears at top)
                moduleEntries.sort(baseComparator.reversed());
            } else {
                // For alphabetical: A to Z (A appears at top)
                moduleEntries.sort(baseComparator);
            }
        }
    }

    private Color getModuleColor(int index) {
        if (rainbow.getValue()) {
            // Improved rainbow implementation with better timing
            long time = System.currentTimeMillis();
            float speed = colorSpeed.getValue().floatValue();
            float timeOffset = (time * speed / 1000.0f) % 360.0f;
            float indexOffset = index * 15.0f; // Space between colors

            float hue = ((timeOffset + indexOffset) % 360.0f) / 360.0f;
            return Color.getHSBColor(hue, 0.85f, 1.0f);
        } else {
            // Use client colors with fallback
            try {
                return ColorUtil.getClientColor(index * 20, 255);
            } catch (Exception e) {
                // Fallback to a nice blue-to-cyan gradient
                float factor = (index * 0.1f) % 1.0f;
                return new Color(
                        (int)(70 + factor * 50),
                        (int)(130 + factor * 125),
                        255,
                        255
                );
            }
        }
    }

    // Helper classes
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