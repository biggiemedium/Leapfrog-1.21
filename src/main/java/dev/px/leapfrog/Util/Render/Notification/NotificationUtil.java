package dev.px.leapfrog.Util.Render.Notification;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.timer.Impl.CountdownTimer;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Utility class for sending desktop notifications using system tray
 *
 * Example:
 *
 * NotificationUtil.info("Hello World!");
 * // or
 * NotificationUtil.success().text("Task completed!").focusGameOnClick().send();
 */
public class NotificationUtil implements Global {

    private static final String DEFAULT_TITLE = "Leapfrog";
    private static TrayIcon trayIcon;
    private static boolean initialized = false;
    private static final Map<ActionListener, CountdownTimer> activeListeners = new ConcurrentHashMap<>();

    /**
     * Initializes the system tray functionality
     *
     * @return true if initialization was successful, false otherwise
     */
    public static boolean initialize() {
        if (initialized) return true;

        if (!SystemTray.isSupported()) {
            return false;
        }

        try {
            SystemTray tray = SystemTray.getSystemTray();
            Image image = createDefaultIcon();

            trayIcon = new TrayIcon(image, "Leapfrog Client");
            trayIcon.setImageAutoSize(true);
            trayIcon.setToolTip("Leapfrog Client");

            tray.add(trayIcon);
            initialized = true;
            return true;
        } catch (AWTException e) {
            return false;
        }
    }

    /**
     * Creates a default icon for the system tray
     *
     * @return A simple default icon
     */
    private static Image createDefaultIcon() {
        BufferedImage icon = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = icon.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color(34, 139, 34));
        g2d.fillOval(0, 0, 16, 16);
        g2d.setColor(Color.WHITE);
        g2d.fillOval(4, 4, 8, 8);
        g2d.dispose();
        return icon;
    }

    /**
     * Creates a new notification builder with default settings
     *
     * @return A new notification builder instance
     */
    public static NotificationBuilder notification() {
        return new NotificationBuilder();
    }

    /**
     * Creates a new info notification builder
     *
     * @return A notification builder configured for info messages
     */
    public static NotificationBuilder info() {
        return new NotificationBuilder().type(NotificationType.INFO);
    }

    /**
     * Creates a new success notification builder
     *
     * @return A notification builder configured for success messages
     */
    public static NotificationBuilder success() {
        return new NotificationBuilder().type(NotificationType.SUCCESS);
    }

    /**
     * Creates a new warning notification builder
     *
     * @return A notification builder configured for warning messages
     */
    public static NotificationBuilder warn() {
        return new NotificationBuilder().type(NotificationType.WARNING);
    }

    /**
     * Creates a new error notification builder
     *
     * @return A notification builder configured for error messages
     */
    public static NotificationBuilder error() {
        return new NotificationBuilder().type(NotificationType.ERROR);
    }

    /**
     * Quick method to send a simple info notification
     *
     * @param message The message to display
     */
    public static void info(String message) {
        info().text(message).send();
    }

    /**
     * Quick method to send a simple success notification
     *
     * @param message The message to display
     */
    public static void success(String message) {
        success().text(message).send();
    }

    /**
     * Quick method to send a simple warning notification
     *
     * @param message The message to display
     */
    public static void warn(String message) {
        warn().text(message).send();
    }

    /**
     * Quick method to send a simple error notification
     *
     * @param message The message to display
     */
    public static void error(String message) {
        error().text(message).send();
    }

    /**
     * Cleans up expired action listeners
     */
    public static void tick() {
        activeListeners.entrySet().removeIf(entry -> {
            CountdownTimer timer = entry.getValue();
            if (timer.finished()) {
                ActionListener listener = entry.getKey();
                if (trayIcon != null) {
                    trayIcon.removeActionListener(listener);
                }
                return true;
            }
            return false;
        });
    }

    /**
     * Shuts down the notification system and removes the tray icon
     */
    public static void shutdown() {
        if (initialized && trayIcon != null) {
            SystemTray.getSystemTray().remove(trayIcon);
            initialized = false;
            trayIcon = null;
            activeListeners.clear();
        }
    }

    /**
     * Predefined notification types with appropriate message types
     */
    public enum NotificationType {
        NORMAL(TrayIcon.MessageType.NONE, ""),
        INFO(TrayIcon.MessageType.INFO, "Info"),
        SUCCESS(TrayIcon.MessageType.INFO, "Success"),
        WARNING(TrayIcon.MessageType.WARNING, "Warning"),
        ERROR(TrayIcon.MessageType.ERROR, "Error");

        private final TrayIcon.MessageType messageType;
        private final String label;

        NotificationType(TrayIcon.MessageType messageType, String label) {
            this.messageType = messageType;
            this.label = label;
        }

        public TrayIcon.MessageType getMessageType() {
            return messageType;
        }

        public String getLabel() {
            return label;
        }
    }

    /**
     * Fluent builder for constructing and sending desktop notifications
     */
    public static class NotificationBuilder {
        private String title = DEFAULT_TITLE;
        private String message = "";
        private NotificationType notificationType = NotificationType.NORMAL;
        private ActionListener clickAction;
        private long displayTime = 5000;

        /**
         * Sets the notification type
         *
         * @param type The notification type to use
         * @return This builder for method chaining
         */
        public NotificationBuilder type(NotificationType type) {
            this.notificationType = type;
            return this;
        }

        /**
         * Sets a custom title for the notification
         *
         * @param title The title to use
         * @return This builder for method chaining
         */
        public NotificationBuilder title(String title) {
            this.title = title;
            return this;
        }

        /**
         * Sets the notification message text
         *
         * @param text The message text
         * @return This builder for method chaining
         */
        public NotificationBuilder text(String text) {
            this.message = text;
            return this;
        }

        /**
         * Sets the display time for the notification
         *
         * @param milliseconds Time in milliseconds to display the notification
         * @return This builder for method chaining
         */
        public NotificationBuilder displayTime(long milliseconds) {
            this.displayTime = milliseconds;
            return this;
        }

        /**
         * Sets an action to perform when the notification is clicked
         *
         * @param action The action to perform on click
         * @return This builder for method chaining
         */
        public NotificationBuilder onClick(Runnable action) {
            this.clickAction = e -> action.run();
            return this;
        }

        /**
         * Sets an action to perform when the notification is clicked
         *
         * @param action The action listener for click events
         * @return This builder for method chaining
         */
        public NotificationBuilder onClick(ActionListener action) {
            this.clickAction = action;
            return this;
        }

        /**
         * Sets an action that attempts to focus the game window when clicked
         *
         * @return This builder for method chaining
         */
        public NotificationBuilder focusGameOnClick() {
            this.clickAction = e -> {
                if (mc != null && mc.getWindow() != null) {
                    try {
                        /**
                         * Try to use GLFW directly to request attention
                         */
                        org.lwjgl.glfw.GLFW.glfwRequestWindowAttention(mc.getWindow().getHandle());
                    } catch (Exception ignored) {
                        /**
                         * If GLFW method fails, try to restore the window if minimized
                         */
                        try {
                            org.lwjgl.glfw.GLFW.glfwRestoreWindow(mc.getWindow().getHandle());
                        } catch (Exception alsoIgnored) {
                            /**
                             * Final fallback - try to focus the window
                             */
                            try {
                                org.lwjgl.glfw.GLFW.glfwFocusWindow(mc.getWindow().getHandle());
                            } catch (Exception finalIgnored) {
                                /**
                                 * All methods failed
                                 */
                            }
                        }
                    }
                }
            };
            return this;
        }

        /**
         * Builds the notification title with type prefix if applicable
         *
         * @return The formatted title
         */
        private String buildTitle() {
            if (!notificationType.getLabel().isEmpty()) {
                return title + " - " + notificationType.getLabel();
            }
            return title;
        }

        /**
         * Sends the constructed notification
         */
        public void send() {
            if (!initialized) {
                if (!initialize()) {
                    return;
                }
            }

            if (trayIcon == null) return;

            try {
                /**
                 * Add click action if specified
                 */
                if (clickAction != null) {
                    trayIcon.addActionListener(clickAction);

                    /**
                     * Schedule removal of the action listener using CountdownTimer
                     */
                    CountdownTimer timer = new CountdownTimer(displayTime);
                    activeListeners.put(clickAction, timer);
                }

                /**
                 * Display the notification
                 */
                trayIcon.displayMessage(
                        buildTitle(),
                        message,
                        notificationType.getMessageType()
                );

            } catch (Exception e) {
                /**
                 * Silently fail if notification cannot be sent
                 */
            }
        }

        /**
         * Sends the notification after a delay
         *
         * @param delayMilliseconds Delay in milliseconds before sending
         */
        public void sendDelayed(long delayMilliseconds) {
            CountdownTimer delayTimer = new CountdownTimer(delayMilliseconds);

            /**
             * Create a simple polling mechanism for the delay
             */
            Thread delayThread = new Thread(() -> {
                while (!delayTimer.finished()) {
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                send();
            });

            delayThread.setDaemon(true);
            delayThread.start();
        }
    }
}