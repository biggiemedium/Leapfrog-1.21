package dev.px.leapfrog.UI.GUI.GlowGUI.Settings;

import dev.px.leapfrog.Setting.Impl.BindSetting;
import dev.px.leapfrog.Util.ADT.Bind;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.util.HashMap;
import java.util.Map;

public class GlowKeybindSettingRenderer extends GlowSettingRenderer<BindSetting> {

    private static final Map<String, Boolean> listeningStates = new HashMap<>();
    private static final Map<String, Animation> pulseAnimations = new HashMap<>();

    @Override
    public void render(long vg, float x, float y, float width, BindSetting setting,
                       boolean isHovered, float alpha, String modulePrefix) {

        renderWithAnimations(vg, x, y, width, setting, modulePrefix, () -> {
            String settingKey = modulePrefix + "." + setting.getName();
            boolean isListening = listeningStates.getOrDefault(settingKey, false);
            boolean hasValidBind = setting.getValue() != null && setting.getValue().isValid();

            // Update pulse animation for listening state
            Animation pulseAnim = pulseAnimations.computeIfAbsent(settingKey,
                    k -> new Animation(800, true, Easing.SINE_IN_OUT));
            pulseAnim.setState(isListening);
            float pulseProgress = (float) pulseAnim.getAnimationFactor();

            // Background
            renderSettingBackground(vg, x, y, width, hasValidBind, isHovered, alpha);

            // Left accent
            renderLeftAccent(vg, x, y, hasValidBind, alpha);

            // Setting name
            renderSettingName(vg, x, y, setting.getName(), hasValidBind, isHovered, alpha, width - 80);

            // Keybind box
            renderKeybindBox(vg, x + width - 65, y + 6, 55, 16, setting, isListening,
                    isHovered, alpha, pulseProgress, modulePrefix);

            // Border
            renderSettingBorder(vg, x, y, width, hasValidBind || isListening, isHovered, alpha);
        });
    }

    @Override
    public boolean handleClick(BindSetting setting, double mouseX, double mouseY,
                               float x, float y, float width) {
        // Check if clicking on keybind box
        float boxX = x + width - 65;
        float boxY = y + 6;
        float boxWidth = 55;
        float boxHeight = 16;

        if (mouseX >= boxX && mouseX <= boxX + boxWidth &&
                mouseY >= boxY && mouseY <= boxY + boxHeight) {

            String settingKey = setting.getName(); // Simplified key
            boolean currentListening = listeningStates.getOrDefault(settingKey, false);
            listeningStates.put(settingKey, !currentListening);

            System.out.println("Keybind listening toggled for: " + setting.getName() + " -> " + !currentListening);
            return true;
        }
        return false;
    }

    @Override
    public boolean handleKeyPress(BindSetting setting, int keyCode, int scanCode, int modifiers) {
        String settingKey = setting.getName(); // Simplified key
        boolean isListening = listeningStates.getOrDefault(settingKey, false);

        if (isListening) {
            // Handle special keys
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                // Cancel listening
                listeningStates.put(settingKey, false);
                System.out.println("Cancelled keybind listening for: " + setting.getName());
                return true;
            } else if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                // Clear bind
                setting.setValue(new Bind(-1));
                listeningStates.put(settingKey, false);
                System.out.println("Cleared keybind for: " + setting.getName());
                return true;
            } else if (keyCode != GLFW.GLFW_KEY_UNKNOWN && keyCode > 0) {
                // Set new bind
                setting.setValue(new Bind(keyCode));
                listeningStates.put(settingKey, false);
                System.out.println("Set keybind for: " + setting.getName() + " to: " + getKeyName(keyCode));
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isListening(BindSetting setting, String modulePrefix) {
        String settingKey = setting.getName(); // Simplified key
        return listeningStates.getOrDefault(settingKey, false);
    }

    private void renderKeybindBox(long vg, float x, float y, float width, float height,
                                  BindSetting setting, boolean isListening, boolean isHovered,
                                  float alpha, float pulseProgress, String modulePrefix) {

        // Animated background
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, y, width, height, 3f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            if (isListening) {
                // Pulsing gradient.json when listening
                float pulseIntensity = 0.15f + pulseProgress * 0.1f;
                NVGColor topColor = NVGColor.calloc(stack);
                topColor.r(pulseIntensity + 0.05f);
                topColor.g(pulseIntensity + 0.05f);
                topColor.b(pulseIntensity + 0.15f);
                topColor.a(alpha);

                NVGColor bottomColor = NVGColor.calloc(stack);
                bottomColor.r(pulseIntensity);
                bottomColor.g(pulseIntensity);
                bottomColor.b(pulseIntensity + 0.1f);
                bottomColor.a(alpha);

                NVGPaint boxPaint = NVGPaint.calloc(stack);
                NanoVG.nvgLinearGradient(vg, x, y, x, y + height, topColor, bottomColor, boxPaint);
                NanoVG.nvgFillPaint(vg, boxPaint);
            } else {
                // Normal state
                NVGColor boxColor = NVGColor.calloc(stack);
                float intensity = isHovered ? 0.16f : 0.13f;
                boxColor.r(intensity); boxColor.g(intensity); boxColor.b(intensity);
                boxColor.a(0.95f * alpha);
                NanoVG.nvgFillColor(vg, boxColor);
            }
        }

        NanoVG.nvgFill(vg);

        // Border with glow effect when listening
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, y, width, height, 3f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor borderColor;
            if (isListening) {
                borderColor = ColorUtil.getNVGColor(
                        ColorUtil.applyOpacity(ColorUtil.getClientColor(240, 255),
                                (int)(120 + pulseProgress * 80)), stack);
                NanoVG.nvgStrokeWidth(vg, 1.0f + pulseProgress * 0.5f);
            } else {
                borderColor = NVGColor.calloc(stack);
                borderColor.r(0.25f + (isHovered ? 0.15f : 0f));
                borderColor.g(0.25f + (isHovered ? 0.15f : 0f));
                borderColor.b(0.25f + (isHovered ? 0.15f : 0f));
                borderColor.a(0.7f * alpha);
                NanoVG.nvgStrokeWidth(vg, 0.5f);
            }
            NanoVG.nvgStrokeColor(vg, borderColor);
        }

        NanoVG.nvgStroke(vg);

        // Key text
        NanoVG.nvgFontFace(vg, "regular_bold");
        NanoVG.nvgFontSize(vg, 9);
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor;
            if (isListening) {
                textColor = ColorUtil.getNVGColor(
                        ColorUtil.applyOpacity(ColorUtil.getClientColor(240, 255), (int)(255 * alpha)), stack);
            } else {
                textColor = NVGColor.calloc(stack);
                textColor.r(0.96f); textColor.g(0.96f); textColor.b(0.96f);
                textColor.a(0.9f * alpha);
            }
            NanoVG.nvgFillColor(vg, textColor);
        }

        String displayText;
        if (isListening) {
            displayText = "...";
        } else {
            Bind bind = setting.getValue();
            displayText = (bind != null && bind.isValid()) ? getKeyName(bind.getBind()) : "NONE";
        }

        NanoVG.nvgText(vg, x + width * 0.5f, y + height * 0.5f, displayText);
    }

    private String getKeyName(int keyCode) {
        if (keyCode <= 0) return "NONE";

        switch(keyCode) {
            case GLFW.GLFW_KEY_ESCAPE: return "ESC";
            case GLFW.GLFW_KEY_SPACE: return "SPACE";
            case GLFW.GLFW_KEY_LEFT_SHIFT:
            case GLFW.GLFW_KEY_RIGHT_SHIFT: return "SHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL:
            case GLFW.GLFW_KEY_RIGHT_CONTROL: return "CTRL";
            case GLFW.GLFW_KEY_LEFT_ALT:
            case GLFW.GLFW_KEY_RIGHT_ALT: return "ALT";
            case GLFW.GLFW_KEY_TAB: return "TAB";
            case GLFW.GLFW_KEY_ENTER: return "ENTER";
            case GLFW.GLFW_KEY_BACKSPACE: return "BACK";
            case GLFW.GLFW_KEY_DELETE: return "DEL";
            case GLFW.GLFW_KEY_UP: return "↑";
            case GLFW.GLFW_KEY_DOWN: return "↓";
            case GLFW.GLFW_KEY_LEFT: return "←";
            case GLFW.GLFW_KEY_RIGHT: return "→";
        }

        String keyName = GLFW.glfwGetKeyName(keyCode, GLFW.glfwGetKeyScancode(keyCode));
        if (keyName != null) return keyName.toUpperCase();

        if (keyCode >= GLFW.GLFW_KEY_F1 && keyCode <= GLFW.GLFW_KEY_F25) {
            return "F" + (keyCode - GLFW.GLFW_KEY_F1 + 1);
        }

        return "K" + keyCode;
    }

    public static void stopAllListening() {
        listeningStates.clear();
    }
}