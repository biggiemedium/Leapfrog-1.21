package dev.px.leapfrog.Util.Math.Waypoints;

/**
 * Enum representing stash status
 */
public enum StashStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    COMPROMISED("Compromised"),
    RAIDED("Raided"),
    ABANDONED("Abandoned");

    private final String displayName;

    StashStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
