package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Module;

import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.UI.Containers.ComponentList;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.Impl.*;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Display.impl.ElementDisplayHandler;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Display.impl.ModuleDisplayHandler;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public class ElementButton extends AbstractComponent {

    private static final float CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float TOGGLE_SQUARE_SIZE = 18f;
    private static final float TOGGLE_SQUARE_PADDING = 10f;
    private static final float SETTINGS_PADDING = 5f;

    // Settings
    private static final float BOOLEAN_BUTTON_HEIGHT = 12f;
    private static final float SLIDER_BUTTON_HEIGHT = 12f;
    private static final float BETWEEN_SLIDER_BUTTON_HEIGHT = 18f;
    private static final float COLOR_PICKER_HEIGHT = 40f;
    private static final float KEY_BUTTON_HEIGHT = 12f;
    private static final float STRING_BUTTON_HEIGHT = 15f;
    private static final float LIST_BUTTON_HEIGHT = 16f;
    private static final float MODE_BUTTON_HEIGHT = 12f;
    private static final float SETTINGS_SPACING = 4f;

    private final Element element;
    private final ElementDisplayHandler handler;
    private Animation toggleAnimation;
    private Animation expandAnimation;
    private boolean expanded;
    private float totalSettingsHeight;

    private ComponentList<SettingButton<?>> settings;

    public ElementButton(Vec2d position, Vec2d size, Element element, ElementDisplayHandler handler) {
        super(position, size);
        this.element = element;
        this.handler = handler;
        this.toggleAnimation = new Animation(200, element.isToggled(), Easing.LINEAR);
        this.expandAnimation = new Animation(200, false, Easing.CUBIC_OUT);
        this.expanded = false;
        this.settings = new ComponentList<>();
        this.totalSettingsHeight = 0;
        initSettings();
    }

    private void initSettings() {
        settings.getComponents().clear();
        float currentY = (float) (getPosition().y + getSize().y + SETTINGS_SPACING);

        for (Setting<?> s : this.element.getAllSettings()) {
            if (s instanceof BooleanSetting) {
                BooleanButton button = new BooleanButton(
                        new Vec2d(getPosition().x + SETTINGS_PADDING, currentY),
                        new Vec2d(getSize().x - (2 * SETTINGS_PADDING), BOOLEAN_BUTTON_HEIGHT),
                        ((BooleanSetting) s)
                );
                settings.addComponent(button);
                currentY += BOOLEAN_BUTTON_HEIGHT + SETTINGS_SPACING;
            } else if (s instanceof NumberSetting) {
                NumberSliderButton button = new NumberSliderButton(
                        new Vec2d(getPosition().x + SETTINGS_PADDING, currentY),
                        new Vec2d(getSize().x - (2 * SETTINGS_PADDING), SLIDER_BUTTON_HEIGHT),
                        ((NumberSetting) s)
                );
                settings.addComponent(button);
                currentY += SLIDER_BUTTON_HEIGHT + SETTINGS_SPACING;
            } else if (s instanceof BindSetting) {
                KeyBindButton button = new KeyBindButton(
                        new Vec2d(getPosition().x + SETTINGS_PADDING, currentY),
                        new Vec2d(getSize().x - (2 * SETTINGS_PADDING), KEY_BUTTON_HEIGHT),
                        ((BindSetting) s)
                );
                settings.addComponent(button);
                currentY += KEY_BUTTON_HEIGHT + SETTINGS_SPACING;
            } else if (s instanceof BoundNumberSetting) {
                BetweenNumberSliderButton button = new BetweenNumberSliderButton(
                        new Vec2d(getPosition().x + SETTINGS_PADDING, currentY),
                        new Vec2d(getSize().x - (2 * SETTINGS_PADDING), BETWEEN_SLIDER_BUTTON_HEIGHT),
                        ((BoundNumberSetting) s)
                );
                settings.addComponent(button);
                currentY += BETWEEN_SLIDER_BUTTON_HEIGHT + SETTINGS_SPACING;
            } else if (s instanceof ColorSetting) {
                ColorButton button = new ColorButton(
                        new Vec2d(getPosition().x + SETTINGS_PADDING, currentY),
                        new Vec2d(getSize().x - (2 * SETTINGS_PADDING), COLOR_PICKER_HEIGHT),
                        ((ColorSetting) s)
                );
                settings.addComponent(button);
                currentY += COLOR_PICKER_HEIGHT + SETTINGS_SPACING;
            } else if (s instanceof StringSetting) {
                StringSettingButton button = new StringSettingButton(
                        new Vec2d(getPosition().x + SETTINGS_PADDING, currentY),
                        new Vec2d(getSize().x - (2 * SETTINGS_PADDING), STRING_BUTTON_HEIGHT),
                        ((StringSetting) s)
                );
                settings.addComponent(button);
                currentY += STRING_BUTTON_HEIGHT + SETTINGS_SPACING;
            } else if (s instanceof ListSetting<?>) {
                ListSetting<?> listSetting = (ListSetting<?>) s;
                ListSettingButton button = new ListSettingButton(
                        new Vec2d(getPosition().x + SETTINGS_PADDING, currentY),
                        new Vec2d(getSize().x - (2 * SETTINGS_PADDING), LIST_BUTTON_HEIGHT),
                        listSetting
                );
                settings.addComponent(button);
                currentY += LIST_BUTTON_HEIGHT + SETTINGS_SPACING;
            } else if (s instanceof ModeSetting) {
                ModeButton button = new ModeButton(
                        new Vec2d(getPosition().x + SETTINGS_PADDING, currentY),
                        new Vec2d(getSize().x - (2 * SETTINGS_PADDING), MODE_BUTTON_HEIGHT),
                        ((ModeSetting) s)
                );
                settings.addComponent(button);
                currentY += MODE_BUTTON_HEIGHT + SETTINGS_SPACING;
            }
        }

        updateSettingsHeight();
    }

    private void updateSettingsHeight() {
        float height = 0;
        for (SettingButton<?> setting : settings.getComponents()) {
            if (isSettingVisible(setting.setting)) {
                height += setting.getSize().y + SETTINGS_SPACING;
            }
        }
        totalSettingsHeight = height;
    }

    private boolean isSettingVisible(Setting<?> setting) {
        return setting.getHideIf() == null || !setting.getHideIf().getAsBoolean();
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        boolean isHovered = isHovered2(mouseX, mouseY);
        toggleAnimation.setState(element.isToggled());

        float currentHeight = (float) (getSize().y + (totalSettingsHeight * expandAnimation.getAnimationFactor()));

        // Draw element background and outline
        drawBackground(context, isHovered, currentHeight);

        // Draw element content (name, description, toggle indicator)
        drawElementContent(context, isHovered);

        // Draw settings if expanded
        if (expandAnimation.getAnimationFactor() > 0) {
            float currentY = (float) (getPosition().y + getSize().y + SETTINGS_SPACING);

            for (SettingButton<?> setting : settings.getComponents()) {
                if (isSettingVisible(setting.setting)) {
                    setting.setPosition(new Vec2d(
                            setting.getPosition().x,
                            currentY
                    ));
                    setting.draw(context, mouseX, mouseY, delta);
                    currentY += setting.getSize().y + SETTINGS_SPACING;
                }
            }
        }

        updateSettingsHeight();
    }

    private void drawBackground(DrawContext context, boolean isHovered, float currentHeight) {
        // Draw background with white outline if hovered
        RenderUtil.drawRectShader(
                context.getMatrices(),
                (float) getPosition().x - 1f,
                (float) getPosition().y - 1f,
                (float) getSize().x + 2f,
                currentHeight + 2f,
                CORNER_RADIUS,
                255,
                isHovered ? ColorUtil.getClientColorInterpolation()[0] : Color.WHITE,
                isHovered ? ColorUtil.getClientColorInterpolation()[1] : Color.WHITE,
                isHovered ? ColorUtil.getClientColorInterpolation()[2] : Color.WHITE,
                isHovered ? ColorUtil.getClientColorInterpolation()[3] : Color.WHITE
        );

        // Main background
        RenderUtil.drawRectShader(
                context.getMatrices(),
                (float) getPosition().x,
                (float) getPosition().y,
                (float) getSize().x,
                currentHeight,
                CORNER_RADIUS,
                255,
                new Color(30, 30, 30)
        );
    }

    private void drawElementContent(DrawContext context, boolean isHovered) {
        float indicatorX = (float) (getPosition().x + getSize().x - TOGGLE_SQUARE_SIZE - TOGGLE_SQUARE_PADDING);
        float indicatorY = (float) (getPosition().y + (getSize().y - TOGGLE_SQUARE_SIZE) / 2);

        RenderUtil.drawRectShaderClientColor(
                context.getMatrices(),
                indicatorX,
                indicatorY,
                (TOGGLE_SQUARE_SIZE) * (float) toggleAnimation.getAnimationFactor(),
                (TOGGLE_SQUARE_SIZE) * (float) toggleAnimation.getAnimationFactor(),
                CORNER_RADIUS,
                255
        );

        FontUtil.regular18.drawString(
                context.getMatrices(),
                element.getName() + (isHovered ? " <" : ""),
                getPosition().x + TEXT_PADDING,
                getPosition().y + TEXT_PADDING,
                new Color(255, 255, 255).getRGB()
        );

        FontUtil.regular12.drawString(
                context.getMatrices(),
                element.getDescription(),
                getPosition().x + TEXT_PADDING,
                getPosition().y + (getSize().y - FontUtil.regular14.getFontHeight(element.getName())),
                new Color(107, 106, 106).getRGB()
        );
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        // Check for main button hover first
        boolean mainButtonHovered = mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y;

        if (mainButtonHovered) {
            if (button == 0) {
                element.toggle();
                toggleAnimation.setState(element.isToggled());
            } else if (button == 1) {
                expanded = !expanded;
                expandAnimation.setState(expanded);
                handler.updateContentHeight();
            }
            return;
        }

        // Then check settings if expanded
        if (expanded && expandAnimation.getAnimationFactor() > 0.1) {
            double settingsStartY = getPosition().y + getSize().y;
            double settingsEndY = settingsStartY + (totalSettingsHeight * expandAnimation.getAnimationFactor());

            if (mouseY >= settingsStartY && mouseY <= settingsEndY &&
                    mouseX >= getPosition().x && mouseX <= getPosition().x + getSize().x) {

                for (SettingButton<?> setting : settings.getComponents()) {
                    if (!isSettingVisible(setting.setting)) continue;

                    if (mouseY >= setting.getPosition().y &&
                            mouseY <= setting.getPosition().y + setting.getSize().y &&
                            mouseX >= setting.getPosition().x &&
                            mouseX <= setting.getPosition().x + setting.getSize().x) {

                        setting.mouseClicked(mouseX, mouseY, button);
                        return;
                    }
                }
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (expanded) {
            double scrollAmount = handler.getScroll().getScrollAmount();
            double adjustedMouseY = mouseY - scrollAmount;

            for (SettingButton<?> setting : settings.getComponents()) {
                if (isSettingVisible(setting.setting)) {
                    setting.mouseReleased(mouseX, adjustedMouseY, button);
                }
            }
        }
    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {
        if (expanded) {
            for (SettingButton<?> setting : settings.getComponents()) {
                if (isSettingVisible(setting.setting)) {
                    setting.onPress(keyCode, scanCode, modifiers);
                }
            }
        }
    }

    private void updateSettingsPositions() {
        float currentY = (float) (getPosition().y + getSize().y + SETTINGS_SPACING);
        for (SettingButton<?> setting : settings.getComponents()) {
            if (isSettingVisible(setting.setting)) {
                setting.setPosition(new Vec2d(
                        getPosition().x + SETTINGS_PADDING,
                        currentY
                ));
                currentY += setting.getSize().y + SETTINGS_SPACING;
            }
        }
        updateSettingsHeight();
    }

    @Override
    public void setPosition(Vec2d position) {
        Vec2d oldPos = this.position;
        super.setPosition(position);

        if (!oldPos.equals(position)) {
            updateSettingsPositions();
        }
    }

    public boolean isHovered2(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public float getCurrentHeight() {
        if (!expanded) {
            return (float) getSize().y;
        } else {
            return (float) (getSize().y + (totalSettingsHeight * expandAnimation.getAnimationFactor()));
        }
    }

    public Element getElement() {
        return element;
    }
}
