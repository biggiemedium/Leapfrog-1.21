package dev.px.leapfrog.Event.Player;

import dev.px.leapfrog.Event.Event;

public class PlayerTickEvent extends Event {
    private Stage stage;

    public PlayerTickEvent(Stage stage) {
        this.stage = stage;
        setStage(stage);
    }
}
