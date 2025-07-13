package dev.px.leapfrog.Util.Math.Waypoints;

/**
 * Enum representing security levels
 */
public enum SecurityLevel {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    MAXIMUM("Maximum");

    private final String displayName;

    SecurityLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
