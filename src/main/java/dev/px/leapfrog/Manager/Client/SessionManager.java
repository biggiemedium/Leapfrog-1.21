package dev.px.leapfrog.Manager.Client;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.ConnectEvent;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.File.Impl.SessionConfig;
import dev.px.leapfrog.Util.Global;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Map;

/**
 * Manages user session data and playtime tracking
 * @author PX
 * @since 2025-05-07
 */
public class SessionManager implements Global {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SessionConfig config;
    private Instant sessionStart;
    private String currentServer;

    /**
     * Creates and initializes the session manager
     */
    public SessionManager() {
        Leapfrog.EVENT_BUS.register(this);

        config = new SessionConfig();
        Leapfrog.CONFIG.register(config);

        Leapfrog.LOGGER.info("SessionManager initialized successfully.");
    }

    /**
     * Gets the session configuration object
     * @return The SessionConfig instance
     */
    public SessionConfig getConfig() {
        return config;
    }

    /**
     * Event handler for server connections
     */
    @Subscribe
    public void onServerConnect(ConnectEvent event) {
        this.currentServer = event.getAddress();
        this.sessionStart = Instant.now();

        if (config.isFirstLogin()) {
            config.setFirstLogin(false);
            config.setFirstLoginDate(new Date());
            config.save();

            String timestamp = LocalDateTime.now(ZoneOffset.UTC).format(DATE_FORMAT);
            String username = mc.getSession().getUsername();
            Leapfrog.LOGGER.info("First login recorded for {} at {}", username, timestamp);
        }

        if (!config.getFirstServerJoinDates().containsKey(currentServer)) {
            config.getFirstServerJoinDates().put(currentServer, new Date());
            config.save();

            Leapfrog.LOGGER.info("First join to server {} recorded", currentServer);
        }
    }

    /**
     * Event handler for server disconnections
     */
    @Subscribe
    public void onServerDisconnect(DisconnectEvent event) {
        if (sessionStart != null && currentServer != null) {
            updatePlaytimes();
        }

        sessionStart = null;
        currentServer = null;
    }

    /**
     * Updates playtime metrics for the current session
     */
    private void updatePlaytimes() {
        long sessionDuration = Duration.between(sessionStart, Instant.now()).toMillis();

        config.setTotalPlaytime(config.getTotalPlaytime() + sessionDuration);

        Map<String, Long> serverPlaytimes = config.getServerPlaytimes();
        serverPlaytimes.put(currentServer,
                serverPlaytimes.getOrDefault(currentServer, 0L) + sessionDuration);

        config.save();

        Leapfrog.LOGGER.debug("Updated playtime for server {}: +{}ms",
                currentServer, sessionDuration);
    }

    /**
     * Gets the total playtime including the current session
     * @return Total playtime in milliseconds
     */
    public long getTotalPlaytime() {
        long totalPlaytime = config.getTotalPlaytime();
        if (sessionStart != null) {
            return totalPlaytime + Duration.between(sessionStart, Instant.now()).toMillis();
        }
        return totalPlaytime;
    }

    /**
     * Gets a formatted string of the total playtime
     * @return Formatted playtime string (e.g., "10d 5h 30m")
     */
    public String getFormattedTotalPlaytime() {
        return formatDuration(getTotalPlaytime());
    }

    /**
     * Gets a formatted string of server-specific playtime
     * @param server Server address
     * @return Formatted playtime string (e.g., "10d 5h 30m")
     */
    public String getFormattedServerPlaytime(String server) {
        Map<String, Long> serverPlaytimes = config.getServerPlaytimes();
        long time = serverPlaytimes.getOrDefault(server, 0L);

        if (sessionStart != null && server.equals(currentServer)) {
            time += Duration.between(sessionStart, Instant.now()).toMillis();
        }

        return formatDuration(time);
    }

    /**
     * Formats a duration in milliseconds into a human-readable string
     * @param millis Duration in milliseconds
     * @return Formatted duration string
     */
    public String formatDuration(long millis) {
        long days = millis / (24 * 60 * 60 * 1000);
        millis %= (24 * 60 * 60 * 1000);
        long hours = millis / (60 * 60 * 1000);
        millis %= (60 * 60 * 1000);
        long minutes = millis / (60 * 1000);

        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0 || days > 0) sb.append(hours).append("h ");
        sb.append(minutes).append("m");

        return sb.toString();
    }

    /**
     * Whether this is the player's first login
     * @return True if this is the first login
     */
    public boolean isFirstLogin() {
        return config.isFirstLogin();
    }

    /**
     * Gets the date of first login, or null if never logged in
     * @return Date of first login
     */
    public Date getFirstLoginDate() {
        return config.getFirstLoginDate();
    }

    /**
     * Gets the most played server
     * @return Map.Entry with server address and playtime, or null if none
     */
    public Map.Entry<String, Long> getMostPlayedServer() {
        Map<String, Long> playtimes = config.getServerPlaytimes();
        if (playtimes.isEmpty()) return null;

        return playtimes.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);
    }

    /**
     * Called when the client is shutting down
     */
    public void shutdown() {
        if (sessionStart != null) {
            updatePlaytimes();
        }
    }
}