package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;
import java.util.concurrent.TimeUnit;

@Element.ElementInterface(name = "Session Stats", description = "Session Statistics Tracker", x = 10, y = 10, anchor = Anchor.TOP_LEFT)
public class SessionStatsElement extends Element {

    private final ColorSetting backgroundColor = new ColorSetting("Background Color", this, new Color(0, 0, 0, 120));
    private final ColorSetting textColor = new ColorSetting("Text Color", this, new Color(255, 255, 255));

    private final BooleanSetting showKills = new BooleanSetting("Show Kills", this, true);
    private final BooleanSetting showDeaths = new BooleanSetting("Show Deaths", this, true);
    private final BooleanSetting showPlaytime = new BooleanSetting("Show Playtime", this, true);

    private final NumberSetting width = new NumberSetting("Width", this, 150, 100, 300, 0);
    private final NumberSetting lineSpacing = new NumberSetting("Line Spacing", this, 12, 10, 20, 1);

    private final long sessionStartTime = System.currentTimeMillis();
    private int kills = 0;
    private int deaths = 0;

    // Animations
    private final Animation fadeInAnimation = new Animation(300, false, Easing.CUBIC_OUT);

    public SessionStatsElement() {
        super();
        updateSize();
        fadeInAnimation.setState(true);
    }

    private void updateSize() {
        int lines = 1; // Header
        if (showKills.getValue()) lines++;
        if (showDeaths.getValue()) lines++;
        if (showPlaytime.getValue()) lines++;

        float height = 8 + (lines * lineSpacing.getValue().floatValue());
        setSize(new Vec2d(width.getValue().doubleValue(), height));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (mc.player == null) return;

        updateSize();

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float elemWidth = width.getValue().floatValue();
        float elemHeight = (float) getSize().y;

        // Draw background
        drawBackground(matrices, x, y, elemWidth, elemHeight, 4, (int) (backgroundColor.getValue().getAlpha() * fadeInAnimation.getAnimationFactor()));

        // Draw title
        String title = "Session Stats";
        HUDFont.drawString(matrices, title, x + 5, y + 4, textColor.getValue().getRGB());

        float lineY = y + 5 + lineSpacing.getValue().floatValue();

        // Draw kills
        if (showKills.getValue()) {
            drawStat(matrices, "Kills", String.valueOf(kills), x + 5, lineY);
            lineY += lineSpacing.getValue().floatValue();
        }

        // Draw deaths
        if (showDeaths.getValue()) {
            drawStat(matrices, "Deaths", String.valueOf(deaths), x + 5, lineY);
            lineY += lineSpacing.getValue().floatValue();
        }

        // Draw playtime
        if (showPlaytime.getValue()) {
            drawStat(matrices, "Playtime", formatTime(System.currentTimeMillis() - sessionStartTime), x + 5, lineY);
        }
    }

    private void drawStat(MatrixStack matrices, String name, String value, float x, float y) {
        // Draw stat name
        HUDFont.drawString(matrices, name + ": ", x, y, textColor.getValue().getRGB());

        // Draw stat value
        float nameWidth = HUDFont.getStringWidth(name + ": ");
        HUDFont.drawString(matrices, value, x + nameWidth, y, textColor.getValue().getRGB());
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