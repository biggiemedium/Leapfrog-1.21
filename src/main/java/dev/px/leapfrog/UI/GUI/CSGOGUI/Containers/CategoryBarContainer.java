package dev.px.leapfrog.UI.GUI.CSGOGUI.Containers;

import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.UI.Containers.Container;
import dev.px.leapfrog.Util.ADT.Pair;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Impl.SmoothStepAnimation;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

import java.awt.*;
import java.util.ArrayList;

public class CategoryBarContainer extends Container implements IComponent {

    private Color color;
    private ArrayList<Pair<Type, Identifier>> categories;
    private Animation slideAnimation;

    public CategoryBarContainer(Vec2d position, Vec2d size, Color color) {
        super(position, size);
        this.color = color;
        this.categories = new ArrayList<>();
        this.slideAnimation = new SmoothStepAnimation(200, 1);

        for(Type t : Type.values()) {

        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        RenderUtil.drawRectShader(context.getMatrices(), (float) getPosition().x, (float) getPosition().y, (float) getSize().x, (float) getSize().y, 4, 255, color);

    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {

    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {

    }
}
