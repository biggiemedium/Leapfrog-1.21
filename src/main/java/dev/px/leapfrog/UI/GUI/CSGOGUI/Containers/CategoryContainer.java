package dev.px.leapfrog.UI.GUI.CSGOGUI.Containers;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.UI.Containers.AlignmentType;
import dev.px.leapfrog.UI.Containers.Container;
import dev.px.leapfrog.UI.Containers.VBox;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.CategoryButton;
import dev.px.leapfrog.UI.Hud.HUDScreen;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.awt.*;

public class CategoryContainer extends Container implements IComponent {

    public final Color backgroundColor;
    public CategoryButton selectedButton;
    private CategoryButton HUDButton;

    // To make my life easier
    private static final float TITLE_START_Y = 12;
    private static final float VBOX_START_Y = 45f;
    private static final float BUTTON_HEIGHT = 14;
    private static final float SIDE_PADDING = 5;
    private static final float HUD_BUTTON_PADDING = 10;

    public CategoryContainer(Vec2d position, Vec2d size, Color backgroundColor) {
        super(position, size);
        this.backgroundColor = backgroundColor;
        initCategories();
    }

    public void initCategories() {
        float startY = (float) getPosition().y + VBOX_START_Y;
        float buttonX = (float) getPosition().x + SIDE_PADDING;

        VBox buttonArray = new VBox(
                startY,
                (float) getSize().x - (SIDE_PADDING * 2),
                BUTTON_HEIGHT,
                8
        );

        for(Type t : Type.values()) {
            buttonArray.addButton(buttonX, t.name(), AlignmentType.LEFT);
        }

        buttonArray.addButton(buttonX, "HUD", AlignmentType.LEFT);
        buttonArray.addButton(buttonX, "Theme", AlignmentType.LEFT);

        getAbstractComponents().addAll(buttonArray.getButtons());

        if (!getAbstractComponents().isEmpty()) {
            selectedButton = (CategoryButton) getAbstractComponents().getFirst();
        }

        float hudButtonY = (float) getPosition().y + (float) getSize().y - BUTTON_HEIGHT - HUD_BUTTON_PADDING;
        this.HUDButton = new CategoryButton(new Vec2d(buttonX, hudButtonY), new Vec2d((float) getSize().x - (SIDE_PADDING * 2), BUTTON_HEIGHT), "HUD Editor", AlignmentType.CENTRE);
        getAbstractComponents().add(HUDButton);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {


        RenderUtil.drawRectShader(
                context.getMatrices(),
                (float) getPosition().x,
                (float) getPosition().y,
                (float) getSize().x,
                (float) getSize().y,
                4.0f,
                255,
                backgroundColor
        );

        for(AbstractComponent component : getAbstractComponents()) {
            if(component instanceof CategoryButton button) {
                if(button == selectedButton) {
                    RenderUtil.drawRectShaderClientColor(
                            context.getMatrices(),
                            (float) button.getPosition().x - 2,
                            (float) button.getPosition().y - 2,
                            (float) button.getSize().x + 4,
                            (float) button.getSize().y + 4,
                            5.0f,
                            230);
                }
                button.draw(context, mouseX, mouseY, delta);
            }
        }

        // Outline HUD button with client color rounded rect
        RenderUtil.drawRectShaderClientColor(
                context.getMatrices(),
                (float) HUDButton.getPosition().x - 2,
                (float) HUDButton.getPosition().y - 2,
                (float) HUDButton.getSize().x + 4,
                (float) HUDButton.getSize().y + 4,
                5.0f,
                230);

        HUDButton.draw(context, mouseX, mouseY, delta);

        // Title above buttons
        FontUtil.regular_bold22.drawStringWithClientColor(
                context.getMatrices(),
                Leapfrog.NAME,
                (float) (getPosition().x + (getSize().x / 2) - (FontUtil.regular_bold22.getStringWidth(Leapfrog.NAME) / 2)),
                (float) getPosition().y + TITLE_START_Y,
                255,
                true
        );

        FontUtil.regular_bold16.drawStringWithClientColor(
                context.getMatrices(),
                "V" + Leapfrog.VERSION,
                (float) (getPosition().x + (getSize().x / 2) + (FontUtil.regular_bold22.getStringWidth(Leapfrog.NAME) / 2)) - FontUtil.regular_bold16.getStringWidth("V" + Leapfrog.VERSION) / 2,
                (float) getPosition().y + TITLE_START_Y + FontUtil.regular_bold22.getFontHeight(Leapfrog.NAME) - 3,
                255,
                true
        );
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        for(AbstractComponent component : getAbstractComponents()) {
            if(component instanceof CategoryButton categoryButton && categoryButton.isHovered(mouseX, mouseY)) {
                if (categoryButton == HUDButton) {
                    // Display HUD editor class
                    displayHUDEditor();
                } else {
                    selectedButton = categoryButton;
                }
                break;
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        for (AbstractComponent component : getAbstractComponents()) {
            component.mouseReleased(mouseX, mouseY, button);
        }
    }

    @Override
    public void setPosition(Vec2d position) {
        Vec2d offset = new Vec2d(
                position.x - this.getPosition().x,
                position.y - this.getPosition().y
        );

        super.setPosition(position);

        for (AbstractComponent component : getAbstractComponents()) {
            component.setPosition(new Vec2d(
                    component.getPosition().x + offset.x,
                    component.getPosition().y + offset.y
            ));
        }
    }

    public void displayHUDEditor() {
        Global.mc.setScreen(new HUDScreen());
    }

    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public CategoryButton getSelectedButton() {
        return selectedButton;
    }
}
