package dev.px.leapfrog.Command;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public abstract class Command {

    private String name;
    private String[] aliases;

    public Command() {
        this.name = getCommand().name();
        this.aliases = getCommand().aliases();
    }

    protected CommandInterface getCommand() {
        return getClass().getAnnotation(CommandInterface.class);
    }

    public abstract void execute(String[] regex);

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String[] getAliases() {
        return aliases;
    }

    public void setAliases(String[] aliases) {
        this.aliases = aliases;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface CommandInterface {

        String name();

        String[] aliases();
    }
}
