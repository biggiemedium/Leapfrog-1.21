package dev.px.leapfrog.Command.impl;

import dev.px.leapfrog.Command.Command;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Util.Render.ChatUtil;
import net.minecraft.util.Formatting;

@Command.CommandInterface(
        name = "Toggle",
        aliases = {"t", "enable", "disable"},
        description = "Toggles a module on or off",
        usage = "toggle <module> [on/off]",
        category = Command.Category.CLIENT
)
public class ToggleCommand extends Command {

    @Override
    public boolean execute(String[] args) {
        if (args.length == 0) {
            ChatUtil.error("Please specify a module name.");
            return false;
        }

        String moduleName = args[0];
        Module module = Leapfrog.MODULE.getModuleByName(() -> moduleName);

        if (module == null) {
            ChatUtil.error("Module not found: " + moduleName);
            return false;
        }

        boolean forceState = false;
        boolean newState = false;

        if (args.length > 1) {
            String stateArg = args[1].toLowerCase();
            if (stateArg.equals("on") || stateArg.equals("true")) {
                forceState = true;
                newState = true;
            } else if (stateArg.equals("off") || stateArg.equals("false")) {
                forceState = true;
                newState = false;
            }
        }

        if (forceState) {
            if (module.isToggled() != newState) {
                module.toggle();
            }
        } else {
            module.toggle();
        }

        if (module.isToggled()) {
            ChatUtil.message()
                    .text(module.getName(), Formatting.WHITE)
                    .text(" is now ", Formatting.GRAY)
                    .text("enabled", Formatting.GREEN)
                    .send();
        } else {
            ChatUtil.message()
                    .text(module.getName(), Formatting.WHITE)
                    .text(" is now ", Formatting.GRAY)
                    .text("disabled", Formatting.RED)
                    .send();
        }

        return true;
    }
}