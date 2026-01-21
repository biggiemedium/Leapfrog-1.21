package dev.px.leapfrog.Module.api;

public enum SubType {

    NONE(""),
    GENERAL("General"),
    OFFENSE("Offense"),
    DEFENSE("Defense"),
    ADVANCED("Advanced"),
    PACKET("Packet"),
    CHAT("Chat"),
    MISC("Misc"),
    SPEED("Speed"),
    ELYTRA("Elytra"),
    FLIGHT("Flight"),
    WORLD("World"),
    ESP("ESP");

    private final String displayName;

    SubType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

}
