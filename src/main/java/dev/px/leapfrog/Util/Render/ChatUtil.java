package dev.px.leapfrog.Util.Render;

import dev.px.leapfrog.Util.Global;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.function.Consumer;

/**
 * Utility class for sending and formatting chat messages
 */
public class ChatUtil implements Global {

    private static final String DEFAULT_PREFIX = "Leapfrog";

    /**
     * Sends a message to the server (global chat)
     * This is the only method that communicates with the server
     *
     * @param message The message to send to the server
     */
    public static void sendGlobalChat(String message) {
        if (mc.player == null) return;
        mc.player.networkHandler.sendChatMessage(message);
    }

    /**
     * Creates a new message builder with default settings
     *
     * @return A new message builder instance
     */
    public static MessageBuilder message() {
        return new MessageBuilder();
    }

    /**
     * Creates a new info message builder
     *
     * @return A message builder configured for info messages
     */
    public static MessageBuilder info() {
        return new MessageBuilder().type(MessageType.INFO);
    }

    /**
     * Creates a new success message builder
     *
     * @return A message builder configured for success messages
     */
    public static MessageBuilder success() {
        return new MessageBuilder().type(MessageType.SUCCESS);
    }

    /**
     * Creates a new warning message builder
     *
     * @return A message builder configured for warning messages
     */
    public static MessageBuilder warn() {
        return new MessageBuilder().type(MessageType.WARNING);
    }

    /**
     * Creates a new error message builder
     *
     * @return A message builder configured for error messages
     */
    public static MessageBuilder error() {
        return new MessageBuilder().type(MessageType.ERROR);
    }

    /**
     * Quick method to send a simple informational message
     *
     * @param message The message to display
     */
    public static void info(String message) {
        info().text(message).send();
    }

    /**
     * Quick method to send a simple success message
     *
     * @param message The message to display
     */
    public static void success(String message) {
        success().text(message).send();
    }

    /**
     * Quick method to send a simple warning message
     *
     * @param message The message to display
     */
    public static void warn(String message) {
        warn().text(message).send();
    }

    /**
     * Quick method to send a simple error message
     *
     * @param message The message to display
     */
    public static void error(String message) {
        error().text(message).send();
    }

    /**
     * Predefined message types with appropriate formatting
     */
    public enum MessageType {
        NORMAL(Formatting.WHITE, ""),
        INFO(Formatting.AQUA, "INFO"),
        SUCCESS(Formatting.GREEN, "SUCCESS"),
        WARNING(Formatting.GOLD, "WARN"),
        ERROR(Formatting.RED, "ERROR"),
        DEBUG(Formatting.GRAY, "DEBUG");

        private final Formatting color;
        private final String label;

        MessageType(Formatting color, String label) {
            this.color = color;
            this.label = label;
        }

        public Formatting getColor() {
            return color;
        }

        public String getLabel() {
            return label;
        }
    }

    /**
     * Fluent builder for constructing and sending chat messages
     * All operations are client-side only
     */
    public static class MessageBuilder {
        private String prefix = DEFAULT_PREFIX;
        private boolean showPrefix = true;
        private MessageType messageType = MessageType.NORMAL;
        private MutableText messageContent = Text.empty();
        private boolean prefixAdded = false;

        /**
         * Sets the message type (affects color and prefix label)
         *
         * @param type The message type to use
         * @return This builder for method chaining
         */
        public MessageBuilder type(MessageType type) {
            this.messageType = type;
            return this;
        }

        /**
         * Sets a custom prefix for this message
         *
         * @param prefix The prefix to use
         * @return This builder for method chaining
         */
        public MessageBuilder prefix(String prefix) {
            this.prefix = prefix;
            return this;
        }

        /**
         * Disables showing the prefix for this message
         *
         * @return This builder for method chaining
         */
        public MessageBuilder noPrefix() {
            this.showPrefix = false;
            return this;
        }

        /**
         * Adds text content to the message
         *
         * @param text The text to add
         * @return This builder for method chaining
         */
        public MessageBuilder text(String text) {
            ensurePrefixAdded();
            messageContent.append(Text.literal(text));
            return this;
        }

        /**
         * Adds formatted text content to the message
         *
         * @param text The text to add
         * @param formatting The formatting to apply
         * @return This builder for method chaining
         */
        public MessageBuilder text(String text, Formatting... formatting) {
            ensurePrefixAdded();
            messageContent.append(Text.literal(text).formatted(formatting));
            return this;
        }

        /**
         * Adds text with a custom style
         *
         * @param text The text to add
         * @param styleModifier Consumer to modify the style
         * @return This builder for method chaining
         */
        public MessageBuilder text(String text, Consumer<Style> styleModifier) {
            ensurePrefixAdded();
            Style style = Style.EMPTY;
            styleModifier.accept(style);
            messageContent.append(Text.literal(text).setStyle(style));
            return this;
        }

        /**
         * Adds clickable text that runs a command when clicked
         *
         * @param text The text to display
         * @param command The command to run when clicked
         * @param hoverText The tooltip text shown on hover
         * @return This builder for method chaining
         */
        public MessageBuilder command(String text, String command, String hoverText) {
            ensurePrefixAdded();
            Style style = Style.EMPTY
                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal(hoverText)));

            messageContent.append(Text.literal(text).setStyle(style));
            return this;
        }

        /**
         * Adds clickable text that suggests a command when clicked
         *
         * @param text The text to display
         * @param command The command to suggest when clicked
         * @param hoverText The tooltip text shown on hover
         * @return This builder for method chaining
         */
        public MessageBuilder suggest(String text, String command, String hoverText) {
            ensurePrefixAdded();
            Style style = Style.EMPTY
                    .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal(hoverText)));

            messageContent.append(Text.literal(text).setStyle(style));
            return this;
        }

        /**
         * Adds text with hover tooltip
         *
         * @param text The text to display
         * @param hoverText The tooltip text shown on hover
         * @return This builder for method chaining
         */
        public MessageBuilder hover(String text, String hoverText) {
            ensurePrefixAdded();
            Style style = Style.EMPTY
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal(hoverText)));

            messageContent.append(Text.literal(text).setStyle(style));
            return this;
        }

        /**
         * Adds a URL that opens when clicked
         *
         * @param text The text to display
         * @param url The URL to open when clicked
         * @return This builder for method chaining
         */
        public MessageBuilder link(String text, String url) {
            ensurePrefixAdded();
            Style style = Style.EMPTY
                    .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal("Click to open URL")));

            messageContent.append(Text.literal(text).setStyle(style));
            return this;
        }

        /**
         * Adds formatted content based on message type
         * Called automatically before adding any content
         */
        private void ensurePrefixAdded() {
            if (prefixAdded) return;

            if (showPrefix) {
                MutableText prefixText = Text.literal("[" + prefix + "]").formatted(Formatting.GRAY);

                if (!messageType.getLabel().isEmpty()) {
                    prefixText.append(Text.literal(" [" + messageType.getLabel() + "]")
                            .formatted(messageType.getColor()));
                }

                prefixText.append(Text.literal(" ").formatted(Formatting.RESET));
                messageContent.append(prefixText);
            }

            prefixAdded = true;
        }

        /**
         * Sends the constructed message to the client chat
         * This is a client-side only operation
         */
        public void send() {
            if (mc.player == null) return;

            ensurePrefixAdded();
            mc.inGameHud.getChatHud().addMessage(messageContent);
        }

        /**
         * Returns the constructed Text object without sending it
         *
         * @return The built Text component
         */
        public Text build() {
            ensurePrefixAdded();
            return messageContent.copy();
        }

        /**
         * Sends the constructed message to the client chat with a delay
         * This is a client-side only operation
         *
         * @param ticks The number of game ticks to delay the message
         */
        public void sendDelayed(int ticks) {
            if (mc.player == null) return;

            ensurePrefixAdded();
            Text finalText = messageContent.copy();

            mc.execute(() -> {
                if (mc.player != null) {
                    mc.inGameHud.getChatHud().addMessage(finalText);
                }
            });
        }
    }
}