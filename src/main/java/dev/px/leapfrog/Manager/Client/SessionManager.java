package dev.px.leapfrog.Manager.Client;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.ConnectEvent;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.File.Impl.SessionConfig;
import dev.px.leapfrog.Util.Global;

import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

/**
 * @author PX
 * @since 2025-05-07
 */
public class SessionManager implements Global {

    private SessionConfig config;
    private Instant sessionStart;
    private String currentServer;

    public SessionManager() {
        Leapfrog.EVENT_BUS.register(this);

        // Register config with the ConfigManager
        config = new SessionConfig();
        Leapfrog.CONFIG.register(config);

        Leapfrog.LOGGER.info("PlaytimeManager initialized successfully.");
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
        }

        // Record first join date for this server if not already recorded
        if (!config.getFirstServerJoinDates().containsKey(currentServer)) {
            config.getFirstServerJoinDates().put(currentServer, new Date());
            config.save();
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

        // Update total playtime
        config.setTotalPlaytime(config.getTotalPlaytime() + sessionDuration);

        // Update server-specific playtime
        Map<String, Long> serverPlaytimes = config.getServerPlaytimes();
        serverPlaytimes.put(currentServer,
                serverPlaytimes.getOrDefault(currentServer, 0L) + sessionDuration);

        config.save();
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
     * Gets the playtime for a specific server including the current session
     * @param server Server address
     * @return Server playtime in milliseconds
     */
    public long getServerPlaytime(String server) {
        Map<String, Long> serverPlaytimes = config.getServerPlaytimes();
        long time = serverPlaytimes.getOrDefault(server, 0L);

        // Add current session if on this server
        if (sessionStart != null && server.equals(currentServer)) {
            time += Duration.between(sessionStart, Instant.now()).toMillis();
        }

        return time;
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
        return formatDuration(getServerPlaytime(server));
    }

    /**
     * Formats a duration in milliseconds into a human-readable string
     * @param millis Duration in milliseconds
     * @return Formatted duration string
     */
    public String formatDuration(long millis) {
        long days = TimeUnit.MILLISECONDS.toDays(millis);
        long hours = TimeUnit.MILLISECONDS.toHours(millis) % 24;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60;

        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0 || days > 0) sb.append(hours).append("h ");
        sb.append(minutes).append("m");

        return sb.toString();
    }

    /**
     * @return Whether this is the player's first login
     */
    public boolean isFirstLogin() {
        return config.isFirstLogin();
    }

    /**
     * @return Date of first login, or null if never logged in
     */
    public Date getFirstLoginDate() {
        return config.getFirstLoginDate();
    }

    /**
     * @param server Server address
     * @return Date of first join to the specified server, or null if never joined
     */
    public Date getFirstServerJoinDate(String server) {
        return config.getFirstServerJoinDates().get(server);
    }

    /**
     * @return Formatted date of first login
     */
    public String getFirstLoginFormatted() {
        Date firstLoginDate = config.getFirstLoginDate();
        if (firstLoginDate == null) return "Never";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(firstLoginDate);
    }

    /**
     * Gets all server playtimes
     * @return Map of server addresses to playtimes in milliseconds
     */
    public Map<String, Long> getAllServerPlaytimes() {
        Map<String, Long> result = new HashMap<>(config.getServerPlaytimes());

        // Add current session if connected to a server
        if (sessionStart != null && currentServer != null) {
            long currentDuration = Duration.between(sessionStart, Instant.now()).toMillis();
            result.put(currentServer,
                    result.getOrDefault(currentServer, 0L) + currentDuration);
        }

        return result;
    }

    /**
     * Gets all server playtimes in a formatted form
     * @return Map of server addresses to formatted playtime strings
     */
    public Map<String, String> getAllServerPlaytimesFormatted() {
        Map<String, String> result = new HashMap<>();
        getAllServerPlaytimes().forEach((server, time) ->
                result.put(server, formatDuration(time)));
        return result;
    }

    /**
     * Gets the most played server
     * @return Map.Entry with server address and playtime, or null if none
     */
    public Map.Entry<String, Long> getMostPlayedServer() {
        Map<String, Long> playtimes = getAllServerPlaytimes();
        if (playtimes.isEmpty()) return null;

        return playtimes.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);
    }

    /**
     * Gets average playtime per day since first login
     * @return Average daily playtime in milliseconds
     */
    public long getAverageDailyPlaytime() {
        Date firstLoginDate = config.getFirstLoginDate();
        if (firstLoginDate == null) return 0;

        long daysSinceFirstLogin = TimeUnit.MILLISECONDS.toDays(
                System.currentTimeMillis() - firstLoginDate.getTime()) + 1;

        return getTotalPlaytime() / daysSinceFirstLogin;
    }

    /**
     * Gets a formatted string of average daily playtime
     * @return Formatted average daily playtime
     */
    public String getFormattedAverageDailyPlaytime() {
        return formatDuration(getAverageDailyPlaytime());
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
