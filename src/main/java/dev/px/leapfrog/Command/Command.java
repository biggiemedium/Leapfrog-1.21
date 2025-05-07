package dev.px.leapfrog.Command;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;
import java.util.List;

/**
 * Base class for all commands in the Leapfrog client
 */
public abstract class Command {

    private final String name;
    private final String[] aliases;
    private final String description;
    private final String usage;
    private final Category category;

    public Command() {
        if (!getClass().isAnnotationPresent(Command.CommandInterface.class)) {
            throw new IllegalStateException("Command class missing @Info annotation: " + getClass().getName());
        }

        Command.CommandInterface info = getClass().getAnnotation(Command.CommandInterface.class);
        this.name = info.name();
        this.aliases = info.aliases();
        this.description = info.description();
        this.usage = info.usage();
        this.category = info.category();
    }

    /**
     * Executes the command with the given arguments
     *
     * @param args Arguments passed to the command
     * @return True if the command was executed successfully, false otherwise
     */
    public abstract boolean execute(String[] args);

    /**
     * @return The primary name of this command
     */
    public String getName() {
        return name;
    }

    /**
     * @return Alternative names for this command
     */
    public String[] getAliases() {
        return aliases;
    }

    /**
     * @return Description of what this command does
     */
    public String getDescription() {
        return description;
    }

    /**
     * @return How to use the command
     */
    public String getUsage() {
        return usage;
    }

    /**
     * @return The category this command belongs to
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Checks if the command matches the given name or any of its aliases
     *
     * @param input The name to check
     * @return True if the name matches this command
     */
    public boolean matches(String input) {
        if (getName().equalsIgnoreCase(input)) {
            return true;
        }

        return Arrays.stream(getAliases())
                .anyMatch(alias -> alias.equalsIgnoreCase(input));
    }

    /**
     * Command categories for organization
     */
    public enum Category {
        CLIENT("Client"),
        COMBAT("Combat"),
        MOVEMENT("Movement"),
        VISUAL("Visual"),
        UTILITY("Utility"),
        MISC("Miscellaneous");

        private final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Annotation for defining command properties
     */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface CommandInterface {
        /**
         * Primary name of the command
         */
        String name();

        /**
         * Alternative names for this command
         */
        String[] aliases() default {};

        /**
         * Description of what the command does
         */
        String description() default "No description provided";

        /**
         * How to use the command (parameters, etc)
         */
        String usage() default "";

        /**
         * Category this command belongs to
         */
        Category category() default Category.MISC;
    }
}