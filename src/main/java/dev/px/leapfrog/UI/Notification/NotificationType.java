package dev.px.leapfrog.UI.Notification;

public enum NotificationType {

    INFO("Info"),
    WARNING("Warning"),
    ERROR("Error");

    private String name;

    NotificationType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
