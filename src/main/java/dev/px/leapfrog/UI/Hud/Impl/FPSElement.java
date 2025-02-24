package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;

@Element.ElementInterface(name = "FPS", x = 5, y = 5, anchor = Anchor.TOP_LEFT)
public class FPSElement extends TextElement {

    @Override
    protected String getText() {
        return "[FPS:] " + mc.getCurrentFps();
    }
}
