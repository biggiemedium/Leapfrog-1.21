package dev.px.leapfrog.Manager.Client;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Command.Command;
import dev.px.leapfrog.Command.impl.ToggleCommand;
import dev.px.leapfrog.Event.Game.Chat.ChatSendEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.Util.Release.Release;

import java.util.ArrayList;
import java.util.Optional;

public class CommandManager extends ArrayList<Command> {

    private static final String COMMAND_PREFIX = ".";

    public CommandManager() {
        register(new ToggleCommand());
    }

    public void register(Command command) {
        if (command == null) {
            throw new IllegalArgumentException("Command cannot be null.");
        }

        if (this.stream().anyMatch(m -> m.getName().equalsIgnoreCase(command.getName()))) {
            throw new IllegalArgumentException("Command already registered: " + command.getName());
        }

        if (Leapfrog.RELEASE == Release.RELEASE) {
            if (command.getClass().isAnnotationPresent(Development.class)) {
                Leapfrog.LOGGER.info("Skipping development module: " + command.getName());
                return;
            }
        }

        this.add(command);
        Leapfrog.LOGGER.info("Registered command: " + command.getName());
    }

    public void executeCommand(String input) {
        String[] parts = input.split(" ", 2);
        String commandName = parts[0].substring(1);
        String[] args = (parts.length > 1) ? parts[1].split(" ") : new String[0];

        Optional<Command> matchingCommand = this.stream()
                .filter(cmd -> cmd.getName().equalsIgnoreCase(commandName) ||
                        containsAlias(cmd, commandName))
                .findFirst();

        if (matchingCommand.isPresent()) {
            matchingCommand.get().execute(args);
        } else {
            Leapfrog.LOGGER.info("Unknown command: " + commandName);
        }
    }

    private boolean containsAlias(Command command, String alias) {
        for (String cmdAlias : command.getAliases()) {
            if (cmdAlias.equalsIgnoreCase(alias)) {
                return true;
            }
        }
        return false;
    }

    @Subscribe
    public void onChat(ChatSendEvent event) {
        String message = event.getMessage().getString();
        if (message.startsWith(COMMAND_PREFIX)) {
            event.cancel();
            executeCommand(message);
        }
    }

}
