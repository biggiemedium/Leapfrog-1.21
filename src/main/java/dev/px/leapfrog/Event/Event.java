package dev.px.leapfrog.Event;


import dev.px.leapfrog.Event.Cancel.Cancellable;

public class Event extends Cancellable {

    private Stage stage;

    public Event() {
        this.stage = Stage.Pre;
    }

    public Event(Stage stage) {
        this.stage = stage;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public enum Stage {
        Pre,
        Post
    }

}
