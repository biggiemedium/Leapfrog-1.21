package dev.px.leapfrog.Manager.Client;

import dev.px.leapfrog.Util.Global;
import net.minecraft.item.Item;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

public class PlayTimeManager extends HashMap<String, Long> implements Global {

    private long loginTime;
    private long firstLoginTime;
    private long lastTickTime;
    private long lastActivityTime;
    private long activePlayTime;
    private long totalPlayTime;
    private static final int AFK_THRESHOLD = 60000;
    private final SimpleDateFormat dateFormat;

    /**
     * Initializes the PlayTimeManager with current time references
     */
    public PlayTimeManager() {
        long now = System.currentTimeMillis();
        loginTime = now;
        lastTickTime = now;
        lastActivityTime = now;

        dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

        loadStats();
    }

    /**
     * Updates the play time statistics
     * Should be called every game tick via a mixin
     */
    public void onTick() {
        if (isNullCheck()) return;

        long currentTime = System.currentTimeMillis();
        long deltaTime = currentTime - lastTickTime;
        lastTickTime = currentTime;

        totalPlayTime += deltaTime;

        boolean isAfk = (currentTime - lastActivityTime) > AFK_THRESHOLD;
        if (!isAfk) {
            activePlayTime += deltaTime;
        }
    }

    /**
     * Records player activity to track AFK status
     * Should be called via mixins on player input events
     */
    public void recordActivity() {
        lastActivityTime = System.currentTimeMillis();
    }

    /**
     * Gets active play time in milliseconds (excluding AFK time)
     */
    public long getActivePlayTime() {
        return activePlayTime;
    }

    /**
     * Gets formatted active play time
     */
    public String getFormattedActivePlayTime() {
        return formatTime(activePlayTime);
    }

    /**
     * Gets total session play time in milliseconds (including AFK time)
     */
    public long getCurrentSessionTime() {
        return System.currentTimeMillis() - loginTime;
    }

    /**
     * Gets formatted current session play time
     */
    public String getFormattedSessionTime() {
        return formatTime(getCurrentSessionTime());
    }

    /**
     * Gets total play time across all sessions in milliseconds
     */
    public long getTotalPlayTime() {
        return totalPlayTime + (System.currentTimeMillis() - lastTickTime);
    }

    /**
     * Gets formatted total play time across all sessions
     */
    public String getFormattedTotalPlayTime() {
        return formatTime(getTotalPlayTime());
    }

    /**
     * Gets the timestamp of first login
     */
    public long getFirstLoginTime() {
        return firstLoginTime;
    }

    /**
     * Gets formatted date of first login in UTC
     */
    public String getFormattedFirstLoginTime() {
        return dateFormat.format(new Date(firstLoginTime));
    }

    /**
     * Gets current date and time in UTC format
     */
    public String getCurrentTime() {
        return dateFormat.format(new Date());
    }

    /**
     * Gets time elapsed since first login
     */
    public String getTimeSinceFirstLogin() {
        return formatTime(System.currentTimeMillis() - firstLoginTime);
    }

    /**
     * Checks if player is currently AFK
     */
    public boolean isAfk() {
        return (System.currentTimeMillis() - lastActivityTime) > AFK_THRESHOLD;
    }

    /**
     * Gets AFK time in current session
     */
    public long getAfkTime() {
        return getCurrentSessionTime() - activePlayTime;
    }

    /**
     * Formats milliseconds into human-readable time string
     */
    private String formatTime(long millis) {
        long hours = TimeUnit.MILLISECONDS.toHours(millis);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60;

        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    /**
     * Saves current play statistics
     * Called on game exit
     */
    public void saveStats() {
        put("totalPlayTime", getTotalPlayTime());
        put("activePlayTime", getActivePlayTime());
        put("firstLoginTime", getFirstLoginTime());
        put("lastLoginTime", loginTime);

        LOGGER.info("Saving play time statistics");
    }

    /**
     * Loads saved play statistics
     * Called on initialization
     */
    public void loadStats() {
        long now = System.currentTimeMillis();

        totalPlayTime = getOrDefault("totalPlayTime", 0L);
        activePlayTime = getOrDefault("activePlayTime", 0L);
        firstLoginTime = getOrDefault("firstLoginTime", now);
    }

    /**
     * Resets session timer without clearing statistics
     */
    public void resetSessionTimer() {
        long now = System.currentTimeMillis();
        loginTime = now;
        lastTickTime = now;
        lastActivityTime = now;
    }

    /**
     * Gets the current day streak (consecutive days played)
     */
    public long getDayStreak() {
        long lastLogin = getOrDefault("lastLoginTime", loginTime);
        long now = System.currentTimeMillis();

        long daysSinceLastLogin = TimeUnit.MILLISECONDS.toDays(now - lastLogin);
        long currentStreak = (long) getOrDefault("currentStreak", 1L);

        if (daysSinceLastLogin == 0) {
            return currentStreak;
        } else if (daysSinceLastLogin == 1) {
            return currentStreak + 1;
        } else {
            put("currentStreak", 1L);
            return 1;
        }
    }

    /**
     * Calculates average daily playtime
     */
    public long getAverageDailyPlaytime() {
        long daysSinceFirstLogin = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - firstLoginTime);
        if (daysSinceFirstLogin < 1) daysSinceFirstLogin = 1;
        return totalPlayTime / daysSinceFirstLogin;
    }

    /**
     * Gets formatted average daily playtime
     */
    public String getFormattedAverageDailyPlaytime() {
        return formatTime(getAverageDailyPlaytime());
    }

    /**
     * Gets the username of current player
     */
    public String getUsername() {
        return mc.getSession().getUsername();
    }

}
