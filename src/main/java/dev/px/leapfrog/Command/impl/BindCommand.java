package dev.px.leapfrog.Command.impl;

import dev.px.leapfrog.Command.Command;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Util.Render.ChatUtil;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

@Command.CommandInterface(
        name = "Bind",
        aliases = {"keybind", "key"},
        description = "Binds a module to a key or shows current binds",
        usage = "bind [module] [key/none]",
        category = Command.Category.CLIENT
)
public class BindCommand extends Command {

    @Override
    public boolean execute(String[] args) {
        if (args.length == 0) {
            showAllBinds();
            return true;
        }

        if (args.length < 2) {
            ChatUtil.error("Please specify both a module and a key.");
            return false;
        }

        String moduleName = args[0];
        String keyName = args[1].toUpperCase();

        Module module = Leapfrog.MODULE.getModuleByName(() -> moduleName);

        if (module == null) {
            ChatUtil.error("Module not found: " + moduleName);
            return false;
        }

        int keyCode;

        if (keyName.equalsIgnoreCase("NONE")) {
            keyCode = -1;
            module.getKeybind().getValue().setBind(keyCode);
            ChatUtil.message()
                    .text("Removed keybind from ")
                    .text(module.getName(), Formatting.AQUA)
                    .send();
            return true;
        }

        try {
            keyCode = getKeyCodeFromName(keyName);
            module.getKeybind().getValue().setBind(keyCode);

            ChatUtil.message()
                    .text("Bound ")
                    .text(module.getName(), Formatting.AQUA)
                    .text(" to key ")
                    .text(keyName, Formatting.WHITE)
                    .send();
            return true;
        } catch (IllegalArgumentException e) {
            ChatUtil.error("Invalid key name: " + keyName);
            return false;
        }
    }

    /**
     * Displays all module key bindings to the player
     */
    private void showAllBinds() {
        ChatUtil.message()
                .text("Module Binds:", Formatting.LIGHT_PURPLE, Formatting.BOLD)
                .send();

        boolean foundBinds = false;

        for (Module module : Leapfrog.MODULE) {
            int keyCode = module.getKeybind().getValue().getBind();
            if (keyCode > 0) {
                foundBinds = true;
                String keyName = getKeyNameFromCode(keyCode);

                ChatUtil.message()
                        .text("- ", Formatting.DARK_GRAY)
                        .text(module.getName(), Formatting.AQUA)
                        .text(" → ", Formatting.GRAY)
                        .text(keyName, Formatting.WHITE)
                        .send();
            }
        }

        if (!foundBinds) {
            ChatUtil.message()
                    .text("No modules currently have keybinds.", Formatting.GRAY)
                    .send();
        }
    }

    /**
     * Converts a key name to its GLFW key code
     *
     * @param keyName The name of the key
     * @return The GLFW key code
     * @throws IllegalArgumentException if the key name is invalid
     */
    private int getKeyCodeFromName(String keyName) {
        try {
            // Try to parse as a GLFW constant
            return InputUtil.fromTranslationKey("key.keyboard." + keyName.toLowerCase()).getCode();
        } catch (Exception e) {
            // Try to handle special cases
            if (keyName.length() == 1 && keyName.matches("[A-Z0-9]")) {
                char c = keyName.charAt(0);
                if (c >= 'A' && c <= 'Z') {
                    return GLFW.GLFW_KEY_A + (c - 'A');
                } else if (c >= '0' && c <= '9') {
                    return GLFW.GLFW_KEY_0 + (c - '0');
                }
            }
            throw new IllegalArgumentException("Invalid key name: " + keyName);
        }
    }

    /**
     * Gets the name of a key from its key code
     *
     * @param keyCode The GLFW key code
     * @return The key name
     */
    private String getKeyNameFromCode(int keyCode) {
        String translationKey = InputUtil.Type.KEYSYM.createFromCode(keyCode).getTranslationKey();
        if (translationKey.startsWith("key.keyboard.")) {
            return translationKey.substring("key.keyboard.".length()).toUpperCase();
        }
        return "KEY_" + keyCode;
    }
}