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

    // Visual Settings
    private final BooleanSetting background = new BooleanSetting("Background", this, true);
    private final BooleanSetting rainbow = new BooleanSetting("Rainbow", this, true);

    // Numerical Settings
    private final NumberSetting height = new NumberSetting("Height", this, 12, 9, 15, 0.5f); // Max 15 now
    private final NumberSetting backgroundAlpha = new NumberSetting("Background Alpha", this, 25, 10, 80, 1,
            () -> !background.getValue());
    private final NumberSetting colorSpeed = new NumberSetting("Color Speed", this, 2.0f, 0.5f, 10.0f, 0.1f);
    private final NumberSetting animationSpeed = new NumberSetting("Animation Speed", this, 250, 100, 500, 1);

    // Internal state
    private List<ModuleEntry> moduleEntries = new ArrayList<>();
    private long lastUpdateTime = 0;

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
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        // Determine positioning based on screen location
        boolean isRightSide = pos.x > screenWidth / 2.0f;
        boolean isBottomSide = pos.y > screenHeight / 2.0f;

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

            String displayText = entry.module.getName();
            float textWidth = getTextWidth(displayText);
            float heightVal = height.getValue().floatValue();

            maxWidth = Math.max(maxWidth, textWidth);
            totalHeight += alphaAnimation * (heightVal + 1.5f); // Small gap between entries
            visibleCount++;
        }

        if (visibleCount == 0) return;

        // Calculate starting position based on screen location
        float startX, startY;
        float yOffset = 0;

        if (isBottomSide) {
            // Bottom side: stack upwards
            startY = (float) pos.y - totalHeight;
        } else {
            // Top side: stack downwards
            startY = (float) pos.y;
        }

        if (isRightSide) {
            // Right side: align text to the left of anchor
            startX = (float) pos.x - maxWidth - 8;
        } else {
            // Left side: align text to the right of anchor
            startX = (float) pos.x + 8;
        }

        visibleCount = 0;
        for (ModuleEntry entry : moduleEntries) {
            if (!entry.module.isToggled() && (entry.animation == null || entry.animation.getAnimationFactor() <= 0.01f)) {
                continue;
            }

            float alphaAnimation = entry.animation != null ? (float) entry.animation.getAnimationFactor() : 1.0f;
            if (alphaAnimation <= 0.01f) continue;

            String displayText = entry.module.getName();
            float textWidth = getTextWidth(displayText);
            float heightVal = height.getValue().floatValue();

            float x = startX;
            float y = startY + (isBottomSide ? totalHeight - yOffset - heightVal - 1.5f : yOffset);

            // Apply slide animation
            if (animationType.getValue().getName().equals("Move in") && entry.animation != null) {
                float slideOffset = (1.0f - alphaAnimation) * 50;
                if (isRightSide) {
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

            renderData.add(new RenderData(displayText, x, y, textWidth, heightVal, finalTextColor, visibleCount, alphaAnimation, isRightSide));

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
                renderSideAccent(data, isRightSide);
            }
        }

        // Render text last using immediate mode font renderer
        for (RenderData data : renderData) {
            renderModuleText(matrices, data);
        }

        // Update element size
        setSize(new Vec2d(Math.max(100, maxWidth + 16), Math.max(20, totalHeight)));
    }

    private void renderModuleBackground(RenderData data) {
        // Use extremely subtle background to avoid text darkening
        float bgAlpha = (backgroundAlpha.getValue().floatValue() / 255.0f) * data.alpha;

        // Very subtle dark background - almost invisible but provides slight contrast
        Color bgColor = new Color(0, 0, 0, Math.max(0, Math.min(255, (int)(bgAlpha * 255))));

        // Render individual rounded rectangles with proper padding
        float padding = 3.5f;
        Leapfrog.NANOVG.drawRoundedRect(
                data.x - padding,
                data.y - 0.5f,
                data.textWidth + (padding * 2),
                data.height + 1,
                3,
                bgColor
        );
    }

    private void renderSideAccent(RenderData data, boolean isRightSide) {
        // Use the exact same color as text for perfect accent matching
        Color accentColor = new Color(
                data.color.getRed(),
                data.color.getGreen(),
                data.color.getBlue(),
                data.color.getAlpha()
        );

        if (isRightSide) {
            // Right side - bar goes on the right edge, aligned with background
            Leapfrog.NANOVG.drawRoundedRect(
                    data.x + data.textWidth + 3.5f,
                    data.y - 0.5f,
                    2,
                    data.height + 1,
                    1,
                    accentColor
            );
        } else {
            // Left side - bar goes on the left edge, aligned with background
            Leapfrog.NANOVG.drawRoundedRect(
                    data.x - 5.5f,
                    data.y - 0.5f,
                    2,
                    data.height + 1,
                    1,
                    accentColor
            );
        }
    }

    private void renderModuleText(MatrixStack matrices, RenderData data) {
        String shadowMode = textShadow.getValue().getName();
        float textY = data.y + (data.height / 2) - (getTextHeight(data.text) / 2) + 1;

        // Render shadow first (if enabled) using immediate mode font renderer
        switch (shadowMode) {
            case "Black":
                // Very subtle black shadow to avoid interfering with background
                Color blackShadow = new Color(0, 0, 0, Math.min(255, (int)(data.color.getAlpha() * 0.3f)));
                renderText(matrices, data.text, data.x + 0.5f, textY + 0.5f, blackShadow.getRGB());
                break;

            case "Colored":
                // Darker version of text color
                Color shadowColor = new Color(
                        Math.max(0, (int)(data.color.getRed() * 0.2f)),
                        Math.max(0, (int)(data.color.getGreen() * 0.2f)),
                        Math.max(0, (int)(data.color.getBlue() * 0.2f)),
                        Math.min(255, (int)(data.color.getAlpha() * 0.3f))
                );
                renderText(matrices, data.text, data.x + 0.5f, textY + 0.5f, shadowColor.getRGB());
                break;
        }

        // Render main text using immediate mode font renderer (crisp, perfect rendering)
        renderText(matrices, data.text, data.x, textY, data.color.getRGB());
    }

    private void updateModuleList() {
        List<Module> allModules = new ArrayList<>();

        // Get all enabled modules or modules with existing animations
        for (Module module : Leapfrog.MODULE) {
            if (module.isToggled() || hasExistingEntry(module)) {
                allModules.add(module);
            }
        }

        // Sort modules
        if (sortMode.getValue().getName().equals("Length")) {
            allModules.sort(Comparator.<Module>comparingDouble(m -> getTextWidth(m.getName())).reversed());
        } else {
            allModules.sort(Comparator.comparing(Module::getName));
        }

        // Update entries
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

            // Remove if animation finished and module disabled
            return !module.isToggled() &&
                    (entry.animation == null || entry.animation.getAnimationFactor() <= 0.01f);
        });

        // Re-sort entries to match module order
        if (sortMode.getValue().getName().equals("Length")) {
            moduleEntries.sort(Comparator.<ModuleEntry>comparingDouble(e -> getTextWidth(e.module.getName())).reversed());
        } else {
            moduleEntries.sort(Comparator.comparing(e -> e.module.getName()));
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
        final String text;
        final float x, y, textWidth, height, alpha;
        final Color color;
        final int index;
        final boolean isRightSide;

        RenderData(String text, float x, float y, float textWidth, float height, Color color, int index, float alpha, boolean isRightSide) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.textWidth = textWidth;
            this.height = height;
            this.color = color;
            this.index = index;
            this.alpha = alpha;
            this.isRightSide = isRightSide;
        }
    }
}