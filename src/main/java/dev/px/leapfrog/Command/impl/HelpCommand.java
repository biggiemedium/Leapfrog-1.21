package dev.px.leapfrog.Command.impl;

import dev.px.leapfrog.Command.Command;
import dev.px.leapfrog.Manager.Client.CommandManager;
import dev.px.leapfrog.Util.Render.ChatUtil;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Command.CommandInterface(
        name = "Help",
        aliases = {"?", "commands"},
        description = "Shows information about available commands",
        usage = "help [command/category]",
        category = Command.Category.CLIENT
)
public class HelpCommand extends Command {

    private final CommandManager commandManager;

    public HelpCommand(CommandManager commandManager) {
        this.commandManager = commandManager;
    }

    @Override
    public boolean execute(String[] args) {
        if (args.length == 0) {
            showCategoriesList();
            return true;
        }

        String query = args[0].toLowerCase();

        try {
            Command.Category category = Command.Category.valueOf(query.toUpperCase());
            showCommandsInCategory(category);
            return true;
        } catch (IllegalArgumentException e) {
            Command command = commandManager.getCommandByName(query);

            if (command != null) {
                showCommandDetails(command);
                return true;
            }
        }

        ChatUtil.error("Unknown command or category: " + query);
        return false;
    }

    private void showCategoriesList() {
        ChatUtil.message()
                .text("Available Command Categories", Formatting.LIGHT_PURPLE, Formatting.BOLD)
                .send();

        Map<Command.Category, Long> categoryCounts = commandManager.getAllCommands().stream()
                .collect(Collectors.groupingBy(Command::getCategory, Collectors.counting()));

        for (Command.Category category : Command.Category.values()) {
            long count = categoryCounts.getOrDefault(category, 0L);
            if (count > 0) {
                ChatUtil.message()
                        .text("- ", Formatting.DARK_GRAY)
                        .text(category.getDisplayName(), Formatting.AQUA)
                        .text(" (", Formatting.GRAY)
                        .text(String.valueOf(count), Formatting.GRAY)
                        .text(" commands)", Formatting.GRAY)
                        .send();
            }
        }

        ChatUtil.message()
                .text("Use ", Formatting.GRAY)
                .text(commandManager.getPrefix() + "help <category>", Formatting.WHITE)
                .text(" to view commands in a category", Formatting.GRAY)
                .send();
    }

    private void showCommandsInCategory(Command.Category category) {
        List<Command> categoryCommands = commandManager.getCommandsByCategory(category);

        ChatUtil.message()
                .text(category.getDisplayName() + " Commands", Formatting.LIGHT_PURPLE, Formatting.BOLD)
                .send();

        for (Command command : categoryCommands) {
            ChatUtil.message()
                    .text("- ", Formatting.DARK_GRAY)
                    .text(command.getName(), Formatting.AQUA)
                    .text(": ", Formatting.GRAY)
                    .text(command.getDescription())
                    .send();
        }

        ChatUtil.message()
                .text("Use ", Formatting.GRAY)
                .text(commandManager.getPrefix() + "help <command>", Formatting.WHITE)
                .text(" for details on a specific command", Formatting.GRAY)
                .send();
    }

    private void showCommandDetails(Command command) {
        ChatUtil.message()
                .text("Command: ", Formatting.LIGHT_PURPLE, Formatting.BOLD)
                .text(command.getName(), Formatting.AQUA)
                .send();

        ChatUtil.message()
                .text("Category: ", Formatting.GRAY)
                .text(command.getCategory().getDisplayName(), Formatting.WHITE)
                .send();

        if (command.getAliases().length > 0) {
            ChatUtil.message()
                    .text("Aliases: ", Formatting.GRAY)
                    .text(String.join(", ", command.getAliases()), Formatting.WHITE)
                    .send();
        }

        ChatUtil.message()
                .text("Description: ", Formatting.GRAY)
                .text(command.getDescription(), Formatting.WHITE)
                .send();

        if (!command.getUsage().isEmpty()) {
            ChatUtil.message()
                    .text("Usage: ", Formatting.GRAY)
                    .text(commandManager.getPrefix() + command.getUsage(), Formatting.WHITE)
                    .send();
        }
    }
}