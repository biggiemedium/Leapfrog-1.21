package dev.px.leapfrog.Util.Math.Waypoints;

public enum StashType {
    BASE("Base"),
    OUTPOST("Outpost"),
    FARM("Farm"),
    STORAGE("Storage"),
    BACKUP("Backup"),
    TEMP("Temporary"),
    PORTAL("Portal Hub"),
    MINE("Mine"),
    OTHER("Other");

    private final String displayName;

    StashType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
