package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;
import net.minecraft.client.network.PlayerListEntry;
import java.awt.Color;

@Element.ElementInterface(name = "Ping", x = 5, y = 45, anchor = Anchor.TOP_LEFT)
public class PingElement extends TextElement {

    private final BooleanSetting showText = new BooleanSetting("Show Prefix", this, true);

    @Override
    protected String getText() {
        if (mc.getNetworkHandler() == null || mc.player == null) return "[Ping] N/A";

        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        if (entry == null) return "[Ping] N/A";

        int ping = entry.getLatency();
        String pingText = showText.getValue() ? String.format("[Ping] %dms", ping) : String.format("%dms", ping);

        return pingText;
    }

}