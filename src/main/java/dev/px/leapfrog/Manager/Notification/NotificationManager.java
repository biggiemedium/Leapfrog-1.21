package dev.px.leapfrog.Manager.Notification;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Game.TickEvent;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Visuals.NanoVGManager;
import dev.px.leapfrog.Util.Constructors.Notificiation.Notification;
import dev.px.leapfrog.Util.Constructors.Notificiation.Impl.*;
import dev.px.leapfrog.Util.Render.Notification.NotificationRenderer;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.nanovg.NanoVG;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Manager responsible for handling and positioning notifications
 * Provides methods for adding, removing, and updating notification positions
 */
public class NotificationManager extends ArrayList<Notification> {

    private final MinecraftClient client = MinecraftClient.getInstance();
    private NotificationRenderer renderer;

    private static final int DROPDOWN_HEIGHT = 21;
    private static final int DROPDOWN_WIDTH = 160;

    private static final int SIDE_HEIGHT = 34;
    private static final int SIDE_WIDTH = 144;

    private static final int PADDING = 5;
    private static final int DROPDOWN_PADDING = 5;
    private static final int SIDE_PADDING = 6;  // was 8, now 80% = ~6

    private static final int SIDE_OFFSET = 12;
    private static final int DROPDOWN_OFFSET = 12;

    // System tray constants
    private static final int TRAY_ICON_SIZE = 24;
    private static final int TRAY_PADDING = 5;

    private NotificationRegisterManager registerManager;

    public NotificationManager() {
        registerManager = new NotificationRegisterManager();

        Leapfrog.EVENT_BUS.register(this);
        initRenderer(Leapfrog.NANOVG);
    }

    /**
     * Initialize the notification renderer
     * Call this after NanoVGManager is initialized
     */
    public void initRenderer(NanoVGManager nvgManager) {
        this.renderer = new NotificationRenderer(nvgManager);
        Leapfrog.LOGGER.info("NotificationRenderer initialized");
    }

    @Subscribe
    public void onRender(Render2DEvent event) {
        if (client.player == null || client.world == null) return;
        if (renderer == null || !renderer.getNanoVGManager().isInitialized()) return;
        if (this.isEmpty()) return;

        long vg = renderer.getNanoVGManager().getContext();
        NanoVG.nvgSave(vg);

        try {
            for (Notification notification : this) {
                if (notification instanceof DropdownNotification) {
                    renderer.renderDropdown((DropdownNotification) notification);
                } else if (notification instanceof SideNotification) {
                    renderer.renderSide((SideNotification) notification);
                } else if (notification instanceof SystemTrayNotification) {
                    renderer.renderSystemTray((SystemTrayNotification) notification);
                }
            }
        } finally {
            NanoVG.nvgRestore(vg);
        }
    }


    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getStage() != dev.px.leapfrog.Event.Event.Stage.Post) return;

        Iterator<Notification> iterator = this.iterator();
        boolean needsUpdate = false;

        while (iterator.hasNext()) {
            Notification notification = iterator.next();
            notification.tick();

            if (notification.isExpired()) {
                iterator.remove();
                needsUpdate = true;
            }
        }

        if (needsUpdate) {
            updatePositions();
        }

        // Update animations
        for (Notification notification : this) {
            notification.updatePosition();
        }
    }

    /**
     * Creates and adds a dropdown notification
     *
     * @param title   The notification title
     * @param text    The notification text
     * @param seconds Duration in seconds
     * @return The created notification
     */
    public DropdownNotification dropdown(String title, String text, int seconds) {
        DropdownNotification notification = new DropdownNotification(title, text, seconds * 1000L);
        add(notification);
        return notification;
    }

    /**
     * Creates and adds a side notification
     *
     * @param title   The notification title
     * @param text    The notification text
     * @param seconds Duration in seconds
     * @return The created notification
     */
    public SideNotification side(String title, String text, int seconds) {
        SideNotification notification = new SideNotification(title, text, seconds * 1000L);
        add(notification);
        return notification;
    }

    /**
     * Creates and adds a system tray notification
     *
     * @param title   The notification title
     * @param text    The notification text
     * @param seconds Duration in seconds (use -1 for persistent)
     * @return The created notification
     */
    public SystemTrayNotification tray(String title, String text, int seconds) {
        SystemTrayNotification notification = new SystemTrayNotification(title, text, seconds * 1000L);
        add(notification);
        return notification;
    }

    /**
     * Adds a notification to the manager
     *
     * @param notification The notification to add
     * @return true
     */
    public boolean add(Notification notification) {
        if (notification == null) {
            throw new IllegalArgumentException("Notification cannot be null.");
        }

        super.add(notification);
        updatePositions();
        return true;
    }

    /**
     * Removes a notification from the manager
     *
     * @param notification The notification to remove
     */
    public boolean remove(Notification notification) {
        boolean removed = super.remove(notification);
        if (removed) {
            updatePositions();
        }
        return removed;
    }

    /**
     * Recalculates positions for all active notifications
     */
    private void updatePositions() {
        if (client.getWindow() == null) return;

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        int dropdownIndex = 0;
        int sideIndex = 0;
        int trayIndex = 0;

        for (Notification notification : this) {
            switch (notification.getType()) {
                case DROPDOWN:
                    calculateDropdownPosition(notification, dropdownIndex, screenWidth);
                    dropdownIndex++;
                    break;

                case SIDE:
                    calculateSidePosition(notification, sideIndex, screenWidth, screenHeight); // Added screenWidth parameter
                    sideIndex++;
                    break;

                case SYSTEM_TRAY:
                    calculateTrayPosition(notification, trayIndex, screenWidth, screenHeight);
                    trayIndex++;
                    break;
            }
        }
    }

    /**
     * Calculates position for dropdown notifications
     */
    private void calculateDropdownPosition(Notification notification, int index, int screenWidth) {
        // Center horizontally at the top
        int targetX = (screenWidth - DROPDOWN_WIDTH) / 2;
        int targetY = DROPDOWN_OFFSET + (index * (DROPDOWN_HEIGHT + DROPDOWN_PADDING));

        notification.setTargetPosition(targetX, targetY);
    }

    /**
     * Calculates position for side notifications (from the bottom-right corner, stacking upward)
     */
    private void calculateSidePosition(Notification notification, int index, int screenWidth, int screenHeight) {
        // Position on the RIGHT side, bottom corner, stacking UPWARD
        int targetX = screenWidth - SIDE_OFFSET - SIDE_WIDTH;

        // Start from bottom and stack upward with proper spacing
        int targetY = screenHeight - SIDE_OFFSET - SIDE_HEIGHT - (index * (SIDE_HEIGHT + SIDE_PADDING));

        // Make sure notifications don't go off top of screen
        if (targetY < SIDE_OFFSET) {
            targetY = SIDE_OFFSET;
        }

        notification.setTargetPosition(targetX, targetY);
    }

    /**
     * Calculates position for system tray notifications
     */
    private void calculateTrayPosition(Notification notification, int index, int screenWidth, int screenHeight) {
        // Position in bottom-right corner like a system tray
        int targetX = screenWidth - SIDE_OFFSET - TRAY_ICON_SIZE - (index * (TRAY_ICON_SIZE + TRAY_PADDING));
        int targetY = screenHeight - SIDE_OFFSET - TRAY_ICON_SIZE;

        notification.setTargetPosition(targetX, targetY);
    }

    /**
     * Gets all notifications of a specific type
     *
     * @param type The type of notifications to filter by
     * @return A list of notifications matching the specified type
     */
    public ArrayList<Notification> getNotificationsByType(Notification.NotificationType type) {
        return this.stream()
                .filter(notification -> notification.getType() == type)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets all notifications of a specific type from a supplier
     *
     * @param type The supplier of the notification type to filter by
     * @return A list of notifications matching the specified type
     */
    public ArrayList<Notification> getNotificationsByType(Supplier<Notification.NotificationType> type) {
        return this.stream()
                .filter(notification -> notification.getType() == type.get())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets a notification by its title
     *
     * @param title The title to search for
     * @return The notification or null if not found
     */
    public Notification getNotificationByTitle(String title) {
        return this.stream()
                .filter(notification -> notification.getTitle().equalsIgnoreCase(title))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets a notification by its title from a supplier
     *
     * @param title The supplier of the title to search for
     * @return The notification or null if not found
     */
    public Notification getNotificationByTitle(Supplier<String> title) {
        return this.stream()
                .filter(notification -> notification.getTitle().equalsIgnoreCase(title.get()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Checks if a notification with the given title exists
     *
     * @param title The title to search for
     * @return True if a notification with that title exists
     */
    public boolean hasNotification(String title) {
        return this.stream()
                .anyMatch(notification -> notification.getTitle().equalsIgnoreCase(title));
    }

    /**
     * Checks if a notification with the given title exists from a supplier
     *
     * @param title The supplier of the title to search for
     * @return True if a notification with that title exists
     */
    public boolean hasNotification(Supplier<String> title) {
        return this.stream()
                .anyMatch(notification -> notification.getTitle().equalsIgnoreCase(title.get()));
    }

    /**
     * Gets all active notifications
     *
     * @return List of all notifications
     */
    public List<Notification> getActiveNotifications() {
        return new ArrayList<>(this);
    }

    /**
     * Clears all notifications
     */
    public void clear() {
        super.clear();
    }

    /**
     * Gets the count of active notifications
     *
     * @return The notification count
     */
    public int getNotificationCount() {
        return this.size();
    }

    /**
     * Gets the count of active notifications of a specific type
     *
     * @param type The type to count
     * @return The count of notifications of that type
     */
    public int getNotificationCount(Notification.NotificationType type) {
        return (int) this.stream()
                .filter(notification -> notification.getType() == type)
                .count();
    }

    public int getNotificationHeight() {
        return DROPDOWN_HEIGHT; // Default to dropdown for backward compatibility
    }

    public int getNotificationWidth() {
        return DROPDOWN_WIDTH; // Default to dropdown for backward compatibility
    }

    public int getDropdownHeight() {
        return DROPDOWN_HEIGHT;
    }

    public int getDropdownWidth() {
        return DROPDOWN_WIDTH;
    }

    public int getSideHeight() {
        return SIDE_HEIGHT;
    }

    public int getSideWidth() {
        return SIDE_WIDTH;
    }

    public int getPadding() {
        return PADDING;
    }

    public int getDropdownPadding() {
        return DROPDOWN_PADDING;
    }

    public int getSidePadding() {
        return SIDE_PADDING;
    }

    public int getSideOffset() {
        return SIDE_OFFSET;
    }

    public int getDropdownOffset() {
        return DROPDOWN_OFFSET;
    }

    public int getTrayIconSize() {
        return TRAY_ICON_SIZE;
    }

    public int getTrayPadding() {
        return TRAY_PADDING;
    }

    public NotificationRegisterManager getRegisterManager() {
        return registerManager;
    }

    public NotificationRenderer getRenderer() {
        return renderer;
    }
}