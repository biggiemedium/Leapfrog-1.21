package dev.px.leapfrog.UI.GUI.DropdownGUI.Settings;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.BindSetting;
import dev.px.leapfrog.Util.ADT.Bind;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

/**
 * Button for keybind settings with conflict notification
 */
public class DropdownKeybindButton extends DropdownSettingButton<Bind> {

    private boolean listening;
    private Animation hoverAnimation;
    private Animation listeningAnimation;
    private Animation notificationAnimation;

    private static final float BIND_BOX_WIDTH = 50f;
    private static final float BIND_BOX_HEIGHT = 14f;
    private static final float CORNER_RADIUS = 3.0f;
    private static final float ACCENT_WIDTH = 2.0f;

    private String notificationText = "";
    private long notificationStartTime;
    private static final long NOTIFICATION_DURATION = 1500;

    /**
     * Creates a new keybind button
     *
     * @param position Position of the button
     * @param size Size of the button
     * @param setting The keybind setting to control
     */
    public DropdownKeybindButton(Vec2d position, Vec2d size, BindSetting setting) {
        super(position, size, setting);
        this.listening = false;
        this.hoverAnimation = new Animation(150, false, Easing.CUBIC_OUT);
        this.listeningAnimation = new Animation(200, false, Easing.CUBIC_OUT);
        this.notificationAnimation = new Animation(300, false, Easing.CUBIC_OUT);
    }

    @Override
    protected void renderSetting(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        hoverAnimation.setState(hovered);
        listeningAnimation.setState(listening);

        boolean showNotification = (System.currentTimeMillis() - notificationStartTime) < NOTIFICATION_DURATION;
        notificationAnimation.setState(showNotification);

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float hoverProgress = (float) hoverAnimation.getAnimationFactor();
        float listeningProgress = (float) listeningAnimation.getAnimationFactor();

        float bindBoxX = x + width - BIND_BOX_WIDTH - NAME_PADDING;
        float bindBoxY = y + (SETTING_HEIGHT - BIND_BOX_HEIGHT) / 2;

        float nameMaxWidth = width - BIND_BOX_WIDTH - (NAME_PADDING * 3);
        String settingName = truncateName(vg, setting.getName(), nameMaxWidth);

        float nameY = y + SETTING_HEIGHT/2;
        renderSettingName(vg, settingName, x + NAME_PADDING, nameY);

        renderBindBox(vg, bindBoxX, bindBoxY, hoverProgress, listeningProgress);
        renderBindText(vg, bindBoxX, bindBoxY, hoverProgress, listeningProgress);

        float notificationProgress = (float) notificationAnimation.getAnimationFactor();
        if (notificationProgress > 0.01f && mc.currentScreen != null) {
            renderGlobalNotification(context, vg, notificationProgress);
        }
    }

    /**
     * Renders the keybind box background
     */
    private void renderBindBox(long vg, float x, float y, float hoverProgress, float listeningProgress) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, BIND_BOX_WIDTH, BIND_BOX_HEIGHT, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor boxColor = NVGColor.calloc(stack);

            if (listening) {
                boxColor.r(0.35f + listeningProgress * 0.1f);
                boxColor.g(0.35f + listeningProgress * 0.1f);
                boxColor.b(0.4f + listeningProgress * 0.1f);
                boxColor.a(0.95f);
            } else {
                boxColor.r(0.22f + hoverProgress * 0.06f);
                boxColor.g(0.22f + hoverProgress * 0.06f);
                boxColor.b(0.24f + hoverProgress * 0.06f);
                boxColor.a(0.9f);
            }

            NanoVG.nvgFillColor(vg, boxColor);
        }

        NanoVGRenderer.fill(vg);

        if (listening) {
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRectVarying(vg, x, y, ACCENT_WIDTH, BIND_BOX_HEIGHT,
                    CORNER_RADIUS, 0, 0, CORNER_RADIUS);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor accentColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 255), stack);
                NanoVG.nvgFillColor(vg, accentColor);
            }

            NanoVGRenderer.fill(vg);
        }
    }

    /**
     * Renders the current key or listening indicator
     */
    private void renderBindText(long vg, float x, float y, float hoverProgress, float listeningProgress) {
        String displayText = listening ? "..." : getBindName(setting.getValue());

        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, 11);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);

            if (listening) {
                float pulse = (float) Math.sin(System.currentTimeMillis() / 200.0) * 0.2f + 0.8f;
                textColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, (int)(230 * pulse)), stack);
            } else {
                textColor.r(1.0f);
                textColor.g(1.0f);
                textColor.b(1.0f);
                textColor.a(0.9f + hoverProgress * 0.1f);
            }

            NanoVG.nvgFillColor(vg, textColor);
        }

        float textX = x + BIND_BOX_WIDTH / 2;
        float textY = y + BIND_BOX_HEIGHT / 2;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor shadowColor = NVGColor.calloc(stack);
            shadowColor.r(0.0f);
            shadowColor.g(0.0f);
            shadowColor.b(0.0f);
            shadowColor.a(0.5f);

            NanoVG.nvgFillColor(vg, shadowColor);
            NanoVG.nvgText(vg, textX + 0.5f, textY + 0.5f, displayText);

            if (listening) {
                float pulse = (float) Math.sin(System.currentTimeMillis() / 200.0) * 0.2f + 0.8f;
                NVGColor textColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, (int)(230 * pulse)), stack);
                NanoVG.nvgFillColor(vg, textColor);
            } else {
                NVGColor textColor = NVGColor.calloc(stack);
                textColor.r(1.0f);
                textColor.g(1.0f);
                textColor.b(1.0f);
                textColor.a(0.9f + hoverProgress * 0.1f);
                NanoVG.nvgFillColor(vg, textColor);
            }
        }

        NanoVG.nvgText(vg, textX, textY, displayText);
    }

    /**
     * Renders a notification popup centered at the bottom of the screen
     */
    private void renderGlobalNotification(DrawContext context, long vg, float progress) {
        float elapsedTime = System.currentTimeMillis() - notificationStartTime;
        float fadeAlpha = Math.min(1.0f, Math.min(progress * 2,
                1.0f - Math.max(0, (elapsedTime - NOTIFICATION_DURATION + 300) / 300)));

        if (fadeAlpha <= 0) return;

        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, 11);

        float[] textBounds = NanoVGRenderer.textBounds(vg, 0, 0, notificationText);
        float textWidth = textBounds[2] - textBounds[0] + 16;
        float textHeight = textBounds[3] - textBounds[1] + 10;

        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        float hotbarTopY = screenHeight - 23;
        float notificationY = hotbarTopY - textHeight - 6;
        float notificationX = (screenWidth - textWidth) / 2;

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, notificationX, notificationY, textWidth, textHeight, 4);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);
            bgColor.r(0.1f);
            bgColor.g(0.1f);
            bgColor.b(0.12f);
            bgColor.a(0.9f * fadeAlpha);
            NanoVG.nvgFillColor(vg, bgColor);
        }
        NanoVGRenderer.fill(vg);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, notificationX, notificationY, textWidth, textHeight, 4);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor borderColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, (int)(180 * fadeAlpha)), stack);
            NanoVG.nvgStrokeWidth(vg, 1.0f);
            NanoVG.nvgStrokeColor(vg, borderColor);
        }
        NanoVGRenderer.stroke(vg);

        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(0.9f);
            textColor.g(0.9f);
            textColor.b(0.9f);
            textColor.a(fadeAlpha);
            NanoVG.nvgFillColor(vg, textColor);
        }

        NanoVG.nvgText(vg, notificationX + textWidth / 2, notificationY + textHeight / 2, notificationText);
    }

    /**
     * Converts a key bind to its display name
     */
    private String getBindName(Bind bind) {
        if (bind == null || bind.getBind() == -1) {
            return "NONE";
        }

        int keyCode = bind.getBind();

        switch(keyCode) {
            case GLFW.GLFW_KEY_ESCAPE:
                return "ESC";
            case GLFW.GLFW_KEY_DELETE:
                return "DEL";
            case GLFW.GLFW_KEY_SPACE:
                return "SPACE";
            case GLFW.GLFW_KEY_LEFT_SHIFT:
            case GLFW.GLFW_KEY_RIGHT_SHIFT:
                return "SHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL:
            case GLFW.GLFW_KEY_RIGHT_CONTROL:
                return "CTRL";
            case GLFW.GLFW_KEY_LEFT_ALT:
            case GLFW.GLFW_KEY_RIGHT_ALT:
                return "ALT";
            case GLFW.GLFW_KEY_TAB:
                return "TAB";
            case GLFW.GLFW_KEY_ENTER:
                return "ENTER";
            case GLFW.GLFW_KEY_BACKSPACE:
                return "BKSP";
        }

        String keyName = GLFW.glfwGetKeyName(keyCode, GLFW.glfwGetKeyScancode(keyCode));

        if (keyName == null) {
            if (keyCode >= GLFW.GLFW_KEY_F1 && keyCode <= GLFW.GLFW_KEY_F25) {
                return "F" + (keyCode - GLFW.GLFW_KEY_F1 + 1);
            }
            return "Key " + keyCode;
        }

        return keyName.toUpperCase();
    }

    /**
     * Truncates text to fit within a specific width
     */
    private String truncateName(long vg, String name, float maxWidth) {
        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, TEXT_SIZE);
        float[] bounds = NanoVGRenderer.textBounds(vg, 0, 0, name);
        float textWidth = bounds[2] - bounds[0];

        if (textWidth <= maxWidth) {
            return name;
        }

        int charCount = name.length();
        while (charCount > 0) {
            String trimmed = name.substring(0, charCount) + "...";
            float[] trimmedBounds = NanoVGRenderer.textBounds(vg, 0, 0, trimmed);
            float trimmedWidth = trimmedBounds[2] - trimmedBounds[0];

            if (trimmedWidth <= maxWidth) {
                return trimmed;
            }
            charCount--;
        }

        return "...";
    }

    /**
     * Finds the module that uses a specific key binding
     */
    private String findModuleWithBinding(int keyCode) {
        for (Module module : Leapfrog.MODULE) {
            for (dev.px.leapfrog.Setting.Setting<?> s : module.getAllSettings()) {
                if (s instanceof BindSetting && s != setting) {
                    BindSetting bindSetting = (BindSetting) s;
                    if (bindSetting.getValue() != null &&
                            bindSetting.getValue().getBind() == keyCode) {
                        return module.getName();
                    }
                }
            }
        }
        return null;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hovered) {
            listening = !listening;
            listeningAnimation.setState(listening);

            if (listening) {
                notificationText = "";
                notificationAnimation.setState(false);
            }
        }
    }

    /**
     * Returns whether this button is currently listening for a keybind
     */
    public boolean isListening() {
        return listening;
    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {
        if (!listening) return;

        // Debug info to track key events
        System.out.println("KeybindButton received key: " + keyCode + " (listening: " + listening + ")");

        // Handle clearing the keybind with ESC, DELETE, or BACKSPACE
        if (keyCode == GLFW.GLFW_KEY_ESCAPE ||
                keyCode == GLFW.GLFW_KEY_DELETE ||
                keyCode == GLFW.GLFW_KEY_BACKSPACE) {

            // Set to no binding
            Bind newBind = new Bind(-1);
            setting.setValue(newBind);

            // Exit listening mode
            listening = false;
            listeningAnimation.setState(false);

            // Show notification
            notificationText = "Keybind removed";
            notificationStartTime = System.currentTimeMillis();
            notificationAnimation.setState(true);

            // Force save to config file immediately
            forceSaveConfig();
            return;
        }

        // Check for conflicts with other module bindings
        String conflictModule = findModuleWithBinding(keyCode);

        // Create new bind
        Bind newBind = new Bind(keyCode);

        // Set the new bind value
        setting.setValue(newBind);

        // Show appropriate notification
        if (conflictModule != null) {
            notificationText = "Already bound to " + conflictModule;
        } else {
            String keyName = getBindName(newBind);
            notificationText = "Bound to " + keyName;
        }

        // Exit listening mode
        listening = false;
        listeningAnimation.setState(false);

        // Show notification
        notificationStartTime = System.currentTimeMillis();
        notificationAnimation.setState(true);

        // Force save to config file immediately
        forceSaveConfig();

        // Debug info to confirm bind was set
        System.out.println("Set keybind to: " + keyCode + " for setting: " + setting.getName());
        if (setting.getParent() instanceof Module) {
            Module module = (Module) setting.getParent();
            System.out.println("Parent module: " + module.getName() + ", category: " + module.getType().name());
        }
    }

    /**
     * Forces the configuration to be saved immediately
     */
    private void forceSaveConfig() {
        try {
            // Save the module config
            if (Leapfrog.CONFIG != null) {
                Leapfrog.CONFIG.getConfig(() -> dev.px.leapfrog.Util.File.Impl.ModuleConfig.class).save();
                Leapfrog.CONFIG.saveAll();
                System.out.println("Config saved successfully");
            } else {
                System.out.println("Config manager is null!");
            }
        } catch (Exception e) {
            System.out.println("Error saving config: " + e.getMessage());
            e.printStackTrace();
        }
    }
}