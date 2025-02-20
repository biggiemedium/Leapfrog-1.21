package dev.px.leapfrog.UI.Containers;

import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.CategoryButton;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import java.util.LinkedList;

public class VBox {

    private final LinkedList<AbstractComponent> buttons;
    private final float startY;
    private final float buttonWidth;
    private final float buttonHeight;
    private float currentY;
    private int offset;

    public VBox(float startY, float buttonWidth, float buttonHeight, int offset) {
        this.buttons = new LinkedList<>();
        this.startY = startY;
        this.currentY = startY;
        this.buttonWidth = buttonWidth;
        this.buttonHeight = buttonHeight;
        this.offset = offset;
    }

    public void addButton(float x, String text, AlignmentType align) {
        CategoryButton button = new CategoryButton(
                new Vec2d(x, currentY),
                new Vec2d(buttonWidth, buttonHeight),
                text,
                align
        );
        buttons.add(button);
        currentY += buttonHeight + offset;
    }

    public LinkedList<AbstractComponent> getButtons() {
        return buttons;
    }
}
