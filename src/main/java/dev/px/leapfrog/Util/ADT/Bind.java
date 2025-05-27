package dev.px.leapfrog.Util.ADT;

import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class Bind {

    private int bind;

    public Bind(int bind) {
        this.bind = bind;
    }

    public int getBind() {
        return bind;
    }

    public void setBind(int bind) {
        this.bind = bind;
    }

    /**
     * Checks if this bind is currently pressed
     * @return True if the key is pressed
     */
    public boolean isPressed() {
        if (bind <= 0) return false;
        return InputUtil.isKeyPressed(GLFW.glfwGetCurrentContext(), bind);
    }

    /**
     * Checks if this bind is valid (not NONE)
     * @return True if the bind is valid
     */
    public boolean isValid() {
        return bind > 0;
    }

    @Override
    public String toString() {
        if (bind <= 0) return "NONE";
        return InputUtil.fromKeyCode(bind, -1).getLocalizedText().getString();
    }
}
