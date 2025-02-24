package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;

@Element.ElementInterface(name = "Server", x = 5, y = 85, anchor = Anchor.TOP_LEFT)
public class ServerElement extends TextElement {

    @Override
    protected String getText() {
        if (mc.getCurrentServerEntry() == null) return "[Server] Singleplayer";

        ServerInfo server = mc.getCurrentServerEntry();

        return String.format("[Server:] %s", server.address);
    }
}
