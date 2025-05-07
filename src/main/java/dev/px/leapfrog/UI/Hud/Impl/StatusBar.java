package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.timer.Impl.CountdownTimer;
import dev.px.leapfrog.Util.Release.Beta;
import net.minecraft.client.util.math.MatrixStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

/**
 * Displays current information just like in the apple iPhone
 */

@Beta
@Element.ElementInterface(name = "Stats Bar", description = "Displays current updates", anchor = Anchor.TOP_CENTER)
public class StatusBar extends Element {

    public StatusBar() {

    }

    private Map<Status, CountdownTimer> statusDisplay = new HashMap<>();

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {

    }

    private class Status {

    }
}
