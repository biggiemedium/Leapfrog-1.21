package dev.px.leapfrog.Event.Input;

import dev.px.leapfrog.Event.Event;

public class InputMouseClickEvent extends Event {

    private int button;

    public InputMouseClickEvent(int button) {
        this.button = button;
    }

    public int getButton() {
        return button;
    }

    public void setButton(int button) {
        this.button = button;
    }
}
