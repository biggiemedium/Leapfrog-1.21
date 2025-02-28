package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

import java.awt.Color;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Element.ElementInterface(name = "Session Stats", description = "Session Statistics Tracker", x = 10, y = 10, anchor = Anchor.TOP_LEFT)
public class SessionStatsElement extends Element {

    private final ColorSetting backgroundColor = new ColorSetting("Background Color", this, new Color(0, 0, 0, 120));
    private final ColorSetting textColor = new ColorSetting("Text Color", this, new Color(255, 255, 255));
    private final ColorSetting valueColor = new ColorSetting("Value Color", this, new Color(170, 214, 255));
    private final ColorSetting headerColor = new ColorSetting("Header Color", this, new Color(255, 170, 0));

    private final BooleanSetting showUsername = new BooleanSetting("Show Username", this, true);
    private final BooleanSetting showPlaytime = new BooleanSetting("Show Playtime", this, true);
    private final BooleanSetting showPosition = new BooleanSetting("Show Position", this, true);
    private final BooleanSetting showFPS = new BooleanSetting("Show FPS", this, true);
    private final BooleanSetting showPing = new BooleanSetting("Show Ping", this, true);
    private final BooleanSetting showTime = new BooleanSetting("Show Time", this, true);
    private final BooleanSetting use24HourFormat = new BooleanSetting("Use 24-Hour Format", this, true);
    private final BooleanSetting showServer = new BooleanSetting("Show Server", this, true);

    private final NumberSetting width = new NumberSetting("Width", this, 150, 100, 300, 0);
    private final NumberSetting lineSpacing = new NumberSetting("Line Spacing", this, 12, 10, 20, 1);

    private final long sessionStartTime = System.currentTimeMillis();
    private int currentFPS = 0;
    private int lastFPSUpdate = 0;
    private int frameCount = 0;

    // Stats tracking
    private int blocksWalked = 0;
    private BlockPos lastPos = null;
    private int playerKills = 0;

    public SessionStatsElement() {
        super();
        updateSize();
    }

    private void updateSize() {
        int lines = 1; // Header
        if (showUsername.getValue()) lines++;
        if (showPlaytime.getValue()) lines++;
        if (showPosition.getValue()) lines++;
        if (showFPS.getValue()) lines++;
        if (showPing.getValue()) lines++;
        if (showTime.getValue()) lines++;
        if (showServer.getValue()) lines++;

        float height = 8 + (lines * lineSpacing.getValue().floatValue());
        setSize(new Vec2d(width.getValue().doubleValue(), height));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (mc.player == null) return;

        updateFPS();
        updateStats();
        updateSize();

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float elemWidth = width.getValue().floatValue();
        float elemHeight = (float) getSize().y;

        // Draw background
        drawBackground(matrices, x, y, elemWidth, elemHeight, 4, backgroundColor.getValue().getAlpha());

        // Draw title
        String title = "Session Stats";
        HUDFont.drawString(matrices, title, x + 5, y + 4, headerColor.getValue().getRGB());

        float lineY = y + 5 + lineSpacing.getValue().floatValue();

        // Draw username
        if (showUsername.getValue()) {
            drawStat(matrices, "Username", mc.player.getName().getString(), x + 5, lineY);
            lineY += lineSpacing.getValue().floatValue();
        }

        // Draw playtime
        if (showPlaytime.getValue()) {
            drawStat(matrices, "Playtime", formatTime(System.currentTimeMillis() - sessionStartTime), x + 5, lineY);
            lineY += lineSpacing.getValue().floatValue();
        }

        // Draw position
        if (showPosition.getValue()) {
            String pos = String.format("%.1f, %.1f, %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            drawStat(matrices, "Position", pos, x + 5, lineY);
            lineY += lineSpacing.getValue().floatValue();
        }

        // Draw FPS
        if (showFPS.getValue()) {
            drawStat(matrices, "FPS", String.valueOf(currentFPS), x + 5, lineY);
            lineY += lineSpacing.getValue().floatValue();
        }

        // Draw ping
        if (showPing.getValue() && mc.getNetworkHandler() != null && mc.player != null) {
            int ping = -1;
            if (mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()) != null) {
                ping = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()).getLatency();
            }
            drawStat(matrices, "Ping", ping == -1 ? "N/A" : ping + "ms", x + 5, lineY);
            lineY += lineSpacing.getValue().floatValue();
        }

        // Draw time
        if (showTime.getValue()) {
            SimpleDateFormat format = use24HourFormat.getValue()
                    ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    : new SimpleDateFormat("yyyy-MM-dd hh:mm:ss a");
            drawStat(matrices, "Time", format.format(new Date()), x + 5, lineY);
            lineY += lineSpacing.getValue().floatValue();
        }

        // Draw server
        if (showServer.getValue()) {
            String server = "Singleplayer";
            if (mc.getCurrentServerEntry() != null) {
                server = mc.getCurrentServerEntry().address;
            }
            drawStat(matrices, "Server", server, x + 5, lineY);
        }
    }

    private void drawStat(MatrixStack matrices, String name, String value, float x, float y) {
        // Draw stat name
        HUDFont.drawString(matrices, name + ": ", x, y, textColor.getValue().getRGB());

        // Draw stat value
        float nameWidth = HUDFont.getStringWidth(name + ": ");
        HUDFont.drawString(matrices, value, x + nameWidth, y, valueColor.getValue().getRGB());
    }

    private void updateFPS() {
        frameCount++;

        int currentTime = (int) (System.currentTimeMillis() / 1000);
        if (currentTime != lastFPSUpdate) {
            currentFPS = frameCount;
            frameCount = 0;
            lastFPSUpdate = currentTime;
        }
    }

    private void updateStats() {
        // Update blocks walked
        if (mc.player != null) {
            BlockPos currentPos = mc.player.getBlockPos();
            if (lastPos != null && !currentPos.equals(lastPos)) {
                blocksWalked += Math.sqrt(
                        Math.pow(currentPos.getX() - lastPos.getX(), 2) +
                                Math.pow(currentPos.getZ() - lastPos.getZ(), 2)
                );
            }
            lastPos = currentPos;
        }
    }

    private String formatTime(long milliseconds) {
        long hours = TimeUnit.MILLISECONDS.toHours(milliseconds);
        milliseconds -= TimeUnit.HOURS.toMillis(hours);

        long minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds);
        milliseconds -= TimeUnit.MINUTES.toMillis(minutes);

        long seconds = TimeUnit.MILLISECONDS.toSeconds(milliseconds);

        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}