package dev.px.leapfrog.Command.impl;

import dev.px.leapfrog.Command.Command;

import java.lang.reflect.Array;
import java.util.Arrays;

@Command.CommandInterface(name = "Toggle", aliases = {"toggle", "enable", "disable"})
public class ToggleCommand extends Command {

    public ToggleCommand() {

    }

    @Override
    public void execute(String[] regex) {
        if(regex.length == 0) {
            return;
        }


    }

}
