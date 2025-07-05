package dev.px.leapfrog.Event.Render.Screen;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.gui.screen.Screen;

public class RenderScreenEvent extends Event {

    private Screen screen;

    public RenderScreenEvent(Screen screen) {
        this.screen = screen;
    }

    public Screen getScreen() {
        return screen;
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }
}
