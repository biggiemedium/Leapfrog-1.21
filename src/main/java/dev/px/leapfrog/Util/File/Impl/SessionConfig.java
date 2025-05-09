package dev.px.leapfrog.Util.File.Impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.px.leapfrog.Util.File.File;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class SessionConfig extends File {

    private boolean isFirstLogin;
    private long totalPlaytime;
    private final Map<String, Long> serverPlaytimes;
    private Date firstLoginDate;
    private final Map<String, Date> firstServerJoinDates;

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
    }

    public boolean isFirstLogin() {
        return isFirstLogin;
    }

    public void setFirstLogin(boolean firstLogin) {
        isFirstLogin = firstLogin;
    }

    public long getTotalPlaytime() {
        return totalPlaytime;
    }

    public void setTotalPlaytime(long totalPlaytime) {
        this.totalPlaytime = totalPlaytime;
    }

    public Map<String, Long> getServerPlaytimes() {
        return serverPlaytimes;
    }

    public Date getFirstLoginDate() {
        return firstLoginDate;
    }

    public void setFirstLoginDate(Date firstLoginDate) {
        this.firstLoginDate = firstLoginDate;
    }

    public Map<String, Date> getFirstServerJoinDates() {
        return firstServerJoinDates;
    }

}
