package dev.px.leapfrog.Event.Game;

import dev.px.leapfrog.Event.Event;

public class KeyPressEvent extends Event {

    private int key;

    public KeyPressEvent(int key) {
        this.key = key;
    }

    public int getKey() {
        return key;
    }

    public void setKey(int key) {
        this.key = key;
    }
}
