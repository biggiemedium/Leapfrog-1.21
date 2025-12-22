package dev.px.leapfrog.Manager.Client;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Manages LeapFrog keybindings using Minecraft's native keybinding system
 */
public class KeybindingManager implements Global {

    public final KeyBinding CSGOGUI_KEY;
    public final KeyBinding DROPDOWNGUI_KEY;
    public final KeyBinding GLOWGUI_KEY;

    /**
     * Creates and initializes the keybinding manager
     */
    public KeybindingManager() {
        CSGOGUI_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "CSGO GUI",
                InputUtil.Type. KEYSYM,
                GLFW. GLFW_KEY_RIGHT,
                "LeapFrog"
        ));

        DROPDOWNGUI_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Dropdown GUI",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_COMMA,
                "LeapFrog"
        ));

        GLOWGUI_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Glow GUI",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT,
                "LeapFrog"
        ));
    }

}