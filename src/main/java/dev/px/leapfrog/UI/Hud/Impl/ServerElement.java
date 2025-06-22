package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;

@Element.ElementInterface(
        name = "Server",
        description = "Displays current server information",
        x = 10,
        y = 30
)
public class ServerElement extends TextElement {

    // Settings
    private final ModeSetting displayMode = new ModeSetting("Display Mode", this)
            .add(new SubMode("Server"), new SubMode("IP"), new SubMode("Address"))
            .setDefault("Server");

    private final BooleanSetting showLabel = new BooleanSetting("Show Label", this, true);
    private final BooleanSetting showPort = new BooleanSetting("Show Port", this, false);
    private final BooleanSetting truncateAddress = new BooleanSetting("Truncate Long Address", this, true);

    private final NumberSetting maxLength = new NumberSetting("Max Length", this, 20, 10, 50, 0,
            () -> !truncateAddress.getValue());

    private final NumberSetting updateRate = new NumberSetting("Update Rate", this, 1.0f, 0.5f, 5.0f, 1);

    // Server tracking
    private String currentServerText = "";
    private long lastUpdateTime = 0;

    // Display states
    private static final String SINGLEPLAYER_TEXT = "Singleplayer";
    private static final String UNKNOWN_TEXT = "Unknown";
    private static final String LOADING_TEXT = "Loading...";

    public ServerElement() {
        super();
    }

    @Override
    protected String getText() {
        // Update server info based on update rate
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime >= (updateRate.getValue().floatValue() * 1000)) {
            updateServerInfo();
            lastUpdateTime = currentTime;
        }

        return formatServerText();
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        super.render(matrices, mouseX, mouseY, delta);
    }

    private void updateServerInfo() {
        if (mc.getCurrentServerEntry() != null) {
            ServerInfo serverInfo = mc.getCurrentServerEntry();
            String address = serverInfo.address;

            // Handle port display
            if (!showPort.getValue() && address.contains(":")) {
                String[] parts = address.split(":");
                if (parts.length >= 2) {
                    // Only remove port if it's the default Minecraft port (25565)
                    try {
                        int port = Integer.parseInt(parts[parts.length - 1]);
                        if (port == 25565) {
                            address = parts[0];
                        }
                    } catch (NumberFormatException e) {
                        // Keep original address if port parsing fails
                    }
                }
            }

            // Handle truncation
            if (truncateAddress.getValue() && address.length() > maxLength.getValue().intValue()) {
                address = address.substring(0, maxLength.getValue().intValue() - 3) + "...";
            }

            currentServerText = address;
        } else if (mc.isInSingleplayer()) {
            currentServerText = SINGLEPLAYER_TEXT;
        } else if (mc.getNetworkHandler() == null) {
            currentServerText = UNKNOWN_TEXT;
        } else {
            currentServerText = LOADING_TEXT;
        }
    }

    private String formatServerText() {
        String mode = displayMode.getValue().getName();

        switch (mode) {
            case "Server":
                return showLabel.getValue() ? "Server: " + currentServerText : currentServerText;
            case "IP":
                return showLabel.getValue() ? "IP: " + currentServerText : currentServerText;
            case "Address":
                return showLabel.getValue() ? "Address: " + currentServerText : currentServerText;
            default:
                return currentServerText;
        }
    }
}