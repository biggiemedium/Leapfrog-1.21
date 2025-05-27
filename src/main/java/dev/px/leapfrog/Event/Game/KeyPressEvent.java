package dev.px.leapfrog.Event.Game;

import dev.px.leapfrog.Event.Event;
import org.lwjgl.glfw.GLFW;

/**
 * Event fired when a key is pressed
 */
public class KeyPressEvent extends Event {

    private final int key;
    private final int scancode;
    private final int action;
    private final int modifiers;

    /**
     * Creates a new key press event
     * @param key The key code
     * @param scancode The scancode
     * @param action The action (press, release, repeat)
     * @param modifiers Bit flags for modifier keys
     */
    public KeyPressEvent(int key, int scancode, int action, int modifiers) {
        this.key = key;
        this.scancode = scancode;
        this.action = action;
        this.modifiers = modifiers;
    }

    /**
     * Gets the key code
     * @return The key code
     */
    public int getKey() {
        return key;
    }

    /**
     * Gets the scancode
     * @return The scancode
     */
    public int getScancode() {
        return scancode;
    }

    /**
     * Gets the action
     * @return The action
     */
    public int getAction() {
        return action;
    }

    /**
     * Gets the modifier keys bit flags
     * @return Modifier keys bit flags
     */
    public int getModifiers() {
        return modifiers;
    }

    /**
     * Checks if shift is held down
     * @return True if shift is held down
     */
    public boolean isShiftDown() {
        return (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
    }

    /**
     * Checks if control is held down
     * @return True if control is held down
     */
    public boolean isControlDown() {
        return (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
    }

    /**
     * Checks if alt is held down
     * @return True if alt is held down
     */
    public boolean isAltDown() {
        return (modifiers & GLFW.GLFW_MOD_ALT) != 0;
    }
}