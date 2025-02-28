package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;
import net.minecraft.client.network.ServerInfo;

@Element.ElementInterface(name = "Server", x = 5, y = 85, anchor = Anchor.TOP_LEFT)
public class ServerElement extends TextElement {

    private final BooleanSetting showPrefix = new BooleanSetting("Show Prefix", this, true);

    @Override
    protected String getText() {
        String prefix = showPrefix.getValue() ? "[Server] " : "";

        if (mc.getCurrentServerEntry() == null) {
            return prefix + "Singleplayer";
        }

        ServerInfo server = mc.getCurrentServerEntry();
        return prefix + server.address;
    }
}