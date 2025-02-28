package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;

@Element.ElementInterface(name = "FPS", x = 5, y = 5, anchor = Anchor.TOP_LEFT)
public class FPSElement extends TextElement {

    private final BooleanSetting showPrefix = new BooleanSetting("Show Prefix", this, true);

    @Override
    protected String getText() {
        String prefix = showPrefix.getValue() ? "[FPS] " : "";
        return prefix + mc.getCurrentFps();
    }
}