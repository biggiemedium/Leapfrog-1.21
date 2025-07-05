package dev.px.leapfrog.Event.Render.Screen;

import dev.px.leapfrog.Event.Event;
import net.minecraft.text.Text;

public class RenderDeathTextEvent extends Event {

    private Text text;

    public RenderDeathTextEvent(Text text) {
        this.text = text;
    }

    public Text getText() {
        return text;
    }

    public void setText(Text text) {
        this.text = text;
    }
}
