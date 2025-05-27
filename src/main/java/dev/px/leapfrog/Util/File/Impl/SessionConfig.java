package dev.px.leapfrog.Util.File.Impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.File.File;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuration file for session-related settings and statistics
 */
public class SessionConfig extends File {

    private boolean isFirstLogin;
    private long totalPlaytime;
    private final Map<String, Long> serverPlaytimes;
    private Date firstLoginDate;
    private final Map<String, Date> firstServerJoinDates;

    /**
     * Creates a new session configuration
     */
    public SessionConfig() {
        super("Session", "Stats");
        this.serverPlaytimes = new HashMap<>();
        this.firstServerJoinDates = new HashMap<>();
    }

    @Override
    public void save() {
        writeValue("isFirstLogin", isFirstLogin);
        writeValue("totalPlaytime", totalPlaytime);
        writeValue("firstLoginDate", firstLoginDate != null ? firstLoginDate.getTime() : -1);

        JsonObject serverPlaytimesJson = new JsonObject();
        for (Map.Entry<String, Long> entry : serverPlaytimes.entrySet()) {
            serverPlaytimesJson.addProperty(entry.getKey(), entry.getValue());
        }
        config.add("serverPlaytimes", serverPlaytimesJson);

        JsonObject firstJoinDatesJson = new JsonObject();
        for (Map.Entry<String, Date> entry : firstServerJoinDates.entrySet()) {
            firstJoinDatesJson.addProperty(entry.getKey(), entry.getValue().getTime());
        }
        config.add("firstServerJoinDates", firstJoinDatesJson);

        write();

        Leapfrog.LOGGER.debug("SessionConfig saved - firstLogin={}", isFirstLogin);
    }

    @Override
    public void load() {
        isFirstLogin = readBoolean("isFirstLogin", true);
        totalPlaytime = readInt("totalPlaytime", 0);
        long firstLoginTime = readInt("firstLoginDate", -1);
        firstLoginDate = firstLoginTime > 0 ? new Date(firstLoginTime) : null;

        serverPlaytimes.clear();
        if (config.has("serverPlaytimes")) {
            JsonObject serverPlaytimesJson = config.getAsJsonObject("serverPlaytimes");
            for (Map.Entry<String, JsonElement> entry : serverPlaytimesJson.entrySet()) {
                serverPlaytimes.put(entry.getKey(), entry.getValue().getAsLong());
            }
        }

        firstServerJoinDates.clear();
        if (config.has("firstServerJoinDates")) {
            JsonObject firstJoinDatesJson = config.getAsJsonObject("firstServerJoinDates");
            for (Map.Entry<String, JsonElement> entry : firstJoinDatesJson.entrySet()) {
                firstServerJoinDates.put(entry.getKey(), new Date(entry.getValue().getAsLong()));
            }
        }

        Leapfrog.LOGGER.info("SessionConfig loaded - firstLogin={}, totalPlaytime={}ms",
                isFirstLogin, totalPlaytime);
    }

    /**
     * Checks if this is the first time the user has logged in
     * @return True if this is the first login
     */
    public boolean isFirstLogin() {
        return isFirstLogin;
    }

    /**
     * Sets whether this is the first login
     * @param firstLogin Whether this is the first login
     */
    public void setFirstLogin(boolean firstLogin) {
        isFirstLogin = firstLogin;
    }

    /**
     * Gets the total playtime across all sessions
     * @return Total playtime in milliseconds
     */
    public long getTotalPlaytime() {
        return totalPlaytime;
    }

    /**
     * Sets the total playtime across all sessions
     * @param totalPlaytime Total playtime in milliseconds
     */
    public void setTotalPlaytime(long totalPlaytime) {
        this.totalPlaytime = totalPlaytime;
    }

    /**
     * Gets the playtimes for each server
     * @return Map of server addresses to playtimes in milliseconds
     */
    public Map<String, Long> getServerPlaytimes() {
        return serverPlaytimes;
    }

    /**
     * Gets the date of the first login
     * @return First login date
     */
    public Date getFirstLoginDate() {
        return firstLoginDate;
    }

    /**
     * Sets the date of the first login
     * @param firstLoginDate First login date
     */
    public void setFirstLoginDate(Date firstLoginDate) {
        this.firstLoginDate = firstLoginDate;
    }

    /**
     * Gets the first join dates for each server
     * @return Map of server addresses to first join dates
     */
    public Map<String, Date> getFirstServerJoinDates() {
        return firstServerJoinDates;
    }
}