package dev.px.leapfrog.Util.Interfaces;

import net.minecraft.client.gui.DrawContext;

public interface IComponent {

    void render(DrawContext context, int mouseX, int mouseY, float delta);

    void mouseClicked(double mouseX, double mouseY, int button);

    void mouseReleased(double mouseX, double mouseY, int button);

    default boolean isHovered(double mouseX, double mouseY) {
        return false;
    }
}
