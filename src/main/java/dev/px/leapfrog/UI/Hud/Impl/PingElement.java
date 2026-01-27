package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.math.MatrixStack;

@Element.ElementInterface(
        name = "Ping",
        description = "Displays current network latency",
        x = 10,
        y = 50
)
public class PingElement extends TextElement {

    // Settings
    private final ModeSetting displayMode = new ModeSetting("Display Mode", this)
            .add(new SubMode("Ping"), new SubMode("ms"), new SubMode("Latency"))
            .setDefault("Ping");

    private final BooleanSetting showLabel = new BooleanSetting("Show Label", this, true);

    // Ping tracking
    private int currentPing = 0;

    // Display states
    private static final String NO_CONNECTION_TEXT = "N/A";

    public PingElement() {
        super();
    }

    @Override
    protected String getText() {
        updatePing();
        return formatPingText();
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        super.render(matrices, mouseX, mouseY, delta);
    }

    private void updatePing() {
        if (mc.getNetworkHandler() == null || mc.player == null) {
            currentPing = -1; // Indicate no connection
            return;
        }

        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        if (entry == null) {
            currentPing = -1;
            return;
        }

        currentPing = entry.getLatency();
    }

    private String formatPingText() {
        if (currentPing == -1) {
            return showLabel.getValue() ? "Ping: " + NO_CONNECTION_TEXT : NO_CONNECTION_TEXT;
        }

        String mode = displayMode.getValue().getName();
        String pingValue = currentPing + "ms";

        switch (mode) {
            case "Ping":
                return showLabel.getValue() ? "Ping: " + pingValue : pingValue;
            case "ms":
                return showLabel.getValue() ? pingValue : String.valueOf(currentPing);
            case "Latency":
                return showLabel.getValue() ? "Latency: " + pingValue : pingValue;
            default:
                return pingValue;
        }
    }
}