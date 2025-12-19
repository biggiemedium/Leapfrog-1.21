package dev.px.leapfrog.Manager.Client;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Command.Command;
import dev.px.leapfrog.Command.impl.BindCommand;
import dev.px.leapfrog.Command.impl.HelpCommand;
import dev.px.leapfrog.Command.impl.SocialCommand;
import dev.px.leapfrog.Command.impl.ToggleCommand;
import dev.px.leapfrog.Event.Game.Chat.ChatSendEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Render.ChatUtil;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class CommandManager {

    private static final String COMMAND_PREFIX = ".";

    private final Map<String, Command> commandMap = new HashMap<>();
    private final List<Command> commands = new ArrayList<>();

    public CommandManager() {
        Leapfrog.EVENT_BUS.register(this);

        register(new HelpCommand(this));
        register(new SocialCommand());
        register(new ToggleCommand());
        register(new BindCommand());
    }

    /**
     * Registers a command to the manager
     */
    public void register(Command command) {
        if (command == null) {
            throw new IllegalArgumentException("Command cannot be null.");
        }

        if (commandMap.containsKey(command.getName().toLowerCase())) {
            throw new IllegalArgumentException("Command already registered with name: " + command.getName());
        }

        for (String alias : command.getAliases()) {
            if (commandMap.containsKey(alias.toLowerCase())) {
                throw new IllegalArgumentException("Command alias already registered: " + alias);
            }
        }

        if (!Leapfrog.RELEASE.shouldLoad(command.getClass())) {
            Leapfrog.LOGGER.info("Skipping unreleased command: " + command.getName());
            return;
        }

        commands.add(command);
        commandMap.put(command.getName().toLowerCase(), command);
        for (String alias : command.getAliases()) {
            commandMap.put(alias.toLowerCase(), command);
        }

        Leapfrog.LOGGER.info("Registered command: " + command.getName());
    }

    /**
     * Process and execute a command from raw input
     */
    public boolean executeCommand(String input) {
        if (!input.startsWith(COMMAND_PREFIX)) {
            return false;
        }

        input = input.substring(COMMAND_PREFIX.length());
        String[] parts = input.split(" ", 2);
        String commandName = parts[0].toLowerCase();
        String[] args = (parts.length > 1) ? parts[1].split(" ") : new String[0];

        Command command = commandMap.get(commandName);

        if (command != null) {
            try {
                return command.execute(args);
            } catch (Exception e) {
                ChatUtil.error("Error executing command: " + e.getMessage());
                Leapfrog.LOGGER.error("Command execution error", e);
                return false;
            }
        } else {
            ChatUtil.error("Unknown command: " + commandName + ". Try " + COMMAND_PREFIX + "help for a list of commands.");
            return false;
        }
    }

    public Command getCommandByName(String name) {
        return commandMap.get(name.toLowerCase());
    }

    public Command getCommandByName(Supplier<String> nameSupplier) {
        return commandMap.get(nameSupplier.get().toLowerCase());
    }

    public List<Command> getCommandsByCategory(Command.Category category) {
        return commands.stream()
                .filter(cmd -> cmd.getCategory() == category)
                .collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    public <T extends Command> T getCommand(Class<T> clazz) {
        return (T) commands.stream()
                .filter(cmd -> cmd.getClass() == clazz)
                .findFirst()
                .orElse(null);
    }

    public List<Command> getAllCommands() {
        return Collections.unmodifiableList(commands);
    }

    public String getPrefix() {
        return COMMAND_PREFIX;
    }

    /**
     * Checks if a string is a valid command name or alias
     */
    public boolean isCommand(String commandName) {
        return commandMap.containsKey(commandName.toLowerCase());
    }

    /**
     * Gets command suggestions based on partial input
     */
    public List<String> getSuggestions(String input) {
        if (input.isEmpty()) {
            return new ArrayList<>(commandMap.keySet());
        }

        String lowercaseInput = input.toLowerCase();
        return commandMap.keySet().stream()
                .filter(cmd -> cmd.startsWith(lowercaseInput))
                .collect(Collectors.toList());
    }

    /**
     * Handle chat messages and process commands
     */
    @Subscribe
    public void onChat(ChatSendEvent event) {
        String message = event.getMessage().getString();

        if (message.startsWith(COMMAND_PREFIX) && event.getType() == ChatSendEvent.SendType.CHAT) {
            event.cancel();
            executeCommand(message);
        }
    }
}