package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;
import java.util.*;

/**
 * HUD element that displays all active modules
 * @author PX
 * @since 2025-03-13 18:45:54
 */
@Element.ElementInterface(name = "Module List", description = "Shows all active modules", x = 5, y = 5, anchor = Anchor.TOP_RIGHT)
public class ArrayListElement extends Element {

    private final BooleanSetting clientColor = new BooleanSetting("Client Color", this, true);
    private final ColorSetting textColor = new ColorSetting("Text Color", this, Color.WHITE, () -> clientColor.getValue());

    private final ModeSetting sortMode = new ModeSetting("Sort Mode", this)
            .add(new SubMode("Length"), new SubMode("Alphabetical"))
            .setDefault("Length");

    private final ModeSetting horizontalAlignment = new ModeSetting("Horizontal", this)
            .add(new SubMode("Left"), new SubMode("Right"))
            .setDefault("Right");

    private final ModeSetting verticalAlignment = new ModeSetting("Vertical", this)
            .add(new SubMode("Up"), new SubMode("Down"))
            .setDefault("Down");

    private final NumberSetting padding = new NumberSetting("Padding", this, 2, 1, 5, 1f);

    private final Map<Module, Animation> moduleAnimations = new HashMap<>();
    private float maxWidth = 0;
    private int totalHeight = 0;

    /**
     * Initialize the array list element with bold font
     */
    public ArrayListElement() {
        super();
        this.HUDFont = FontUtil.regular_bold18;
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (mc.player == null) return;

        List<Module> modules = getActiveModules();
        updateAnimations(modules);
        updateSize(modules);

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;

        float paddingValue = padding.getValue().floatValue();
        float currentY = y;

        boolean isRightAligned = horizontalAlignment.getValue().getName().equals("Right");
        boolean isUpAligned = verticalAlignment.getValue().getName().equals("Up");

        // For upward alignment, reverse the list to draw from bottom to top
        if (isUpAligned) {
            Collections.reverse(modules);
        }

        for (Module module : modules) {
            Animation animation = moduleAnimations.get(module);
            if (animation == null || animation.getAnimationFactor() <= 0.01) continue;

            double animFactor = animation.getAnimationFactor();

            String moduleText = getFullModuleText(module);
            float textWidth = HUDFont.getStringWidth(moduleText);
            float textHeight = HUDFont.getFontHeight(moduleText);

            float moduleWidth = textWidth + (paddingValue * 2);
            float moduleHeight = textHeight + (paddingValue);

            // For upward alignment, position text above anchor point
            if (isUpAligned) {
                currentY = y - moduleHeight;
            }

            float textX;

            if (isRightAligned) {
                textX = x - textWidth - paddingValue;

                if (animFactor < 1.0) {
                    textX += (1.0f - animFactor) * moduleWidth;
                }
            } else {
                textX = x + paddingValue;

                if (animFactor < 1.0) {
                    textX -= (1.0f - animFactor) * moduleWidth;
                }
            }

            float textY = currentY + paddingValue;

            int alpha = (int) (255 * animFactor);

            if (clientColor.getValue()) {
                HUDFont.drawStringWithClientColor(matrices, moduleText, textX, textY, alpha, false);
            } else {
                int textRgb = new Color(
                        textColor.getValue().getRed(),
                        textColor.getValue().getGreen(),
                        textColor.getValue().getBlue(),
                        alpha).getRGB();

                HUDFont.drawString(matrices, moduleText, textX, textY, textRgb);
            }

            if (isUpAligned) {
                y -= moduleHeight;
            } else {
                currentY += moduleHeight;
            }
        }
    }

    /**
     * Get active modules and sort them
     * @return List of sorted active modules
     */
    private List<Module> getActiveModules() {
        List<Module> modules = new ArrayList<>();

        for (Module module : Leapfrog.MODULE) {
            if (module.isToggled()) {
                if(module.getDrawn().getValue()) {
                    continue;
                }
                modules.add(module);
            }
        }

        if (sortMode.getValue().getName().equals("Length")) {
            modules.sort((m1, m2) -> {
                String m1Text = getFullModuleText(m1);
                String m2Text = getFullModuleText(m2);
                return Integer.compare(m2Text.length(), m1Text.length());
            });
        } else {
            modules.sort(Comparator.comparing(Module::getName));
        }

        return modules;
    }

    /**
     * Get module text with metadata if available
     * @param module The module to get text for
     * @return Module name with metadata in brackets if available
     */
    private String getFullModuleText(Module module) {
        String text = module.getName();
        String metaData = module.getMetaData();
        if (metaData != null && !metaData.isEmpty()) {
            text += " [" + metaData + "]";
        }
        return text;
    }

    /**
     * Update animations for modules
     * @param activeModules Current list of active modules
     */
    private void updateAnimations(List<Module> activeModules) {
        for (Module module : activeModules) {
            moduleAnimations.computeIfAbsent(module,
                    m -> new Animation(300f, true, Easing.CUBIC_OUT));
        }

        Iterator<Map.Entry<Module, Animation>> iterator = moduleAnimations.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Module, Animation> entry = iterator.next();
            Module module = entry.getKey();
            Animation animation = entry.getValue();

            boolean active = activeModules.contains(module);

            if (animation.getState() != active) {
                animation.setState(active);
            }

            if (!active && animation.getAnimationFactor() <= 0.01) {
                iterator.remove();
            }
        }
    }

    /**
     * Update element size based on modules and settings
     * @param modules Current list of modules to display
     */
    private void updateSize(List<Module> modules) {
        maxWidth = 0;
        totalHeight = 0;
        float paddingValue = padding.getValue().floatValue() * 2;

        for (Module module : modules) {
            Animation animation = moduleAnimations.get(module);
            if (animation == null || animation.getAnimationFactor() <= 0.01) continue;

            String text = getFullModuleText(module);
            float textWidth = HUDFont.getStringWidth(text) + paddingValue;
            float textHeight = HUDFont.getFontHeight(text) + paddingValue;

            maxWidth = Math.max(maxWidth, textWidth);
            totalHeight += textHeight;
        }

        setSize(new Vec2d(maxWidth, Math.max(totalHeight, 10)));
    }
}