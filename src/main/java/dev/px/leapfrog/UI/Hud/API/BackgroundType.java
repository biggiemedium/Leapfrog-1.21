package dev.px.leapfrog.UI.Hud.API;

public enum BackgroundType {
    NONE("None"),
    HUD_SHADER("HUD Shader"),
    BLURRY("Blurry"),
    OUTLINED("Outlined");

    private final String displayName;

    BackgroundType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
