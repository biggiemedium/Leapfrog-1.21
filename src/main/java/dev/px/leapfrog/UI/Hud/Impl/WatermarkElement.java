package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

import java.awt.Color;

/**
 * @author biggiemedium
 * @created 2025-03-02 04:33:39
 */
@Element.ElementInterface(
        name = "Watermark",
        description = "Leapfrog Client",
        x = 5,
        y = 5,
        anchor = Anchor.TOP_LEFT
)
public class WatermarkElement extends Element {

    private static final Identifier LOGO = Identifier.of("leapfrog", "froggyupscaled.png");
    private static final float LOGO_SIZE = 32.0f;

    // Display Settings
    private final ModeSetting displayMode;
    private final BooleanSetting showBackground = new BooleanSetting("Show Background", this, true);
    private final BooleanSetting showVersion = new BooleanSetting("Show Version", this, true);
    private final BooleanSetting useClientColors = new BooleanSetting("Use Client Colors", this, true);

    // Style Settings
    private final NumberSetting backgroundRadius = new NumberSetting("Corner Radius", this, 4, 0, 10, 0.5f);
    private final NumberSetting backgroundOpacity = new NumberSetting("Background Alpha", this, 180, 0, 255, 1);
    private final NumberSetting spacing = new NumberSetting("Spacing", this, 6, 0, 12, 0.5f);

    // Color Settings
    private final ColorSetting textColor = new ColorSetting("Text Color", this, Color.WHITE);

    // Cache
    private String cachedVersion = "";
    private long lastUpdateTime = 0;

    public WatermarkElement() {
        super();

        this.displayMode = new ModeSetting("Mode", this)
                .add(new SubMode("Full"), new SubMode("Minimal"), new SubMode("Logo Only"))
                .setDefault("Full");

        updateSize();
    }

    private void updateCachedValues() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime > 1000) {
            cachedVersion = Leapfrog.VERSION;
            lastUpdateTime = currentTime;
            updateSize();
        }
    }

    private void updateSize() {
        float totalWidth = 0;
        float totalHeight = LOGO_SIZE;
        float sidePadding = 8;
        float verticalPadding = 2;

        // Calculate logo dimensions
        SubMode currentMode = (SubMode) displayMode.getValue();
        if (!currentMode.getName().equals("Text Only")) {
            totalWidth += LOGO_SIZE;
        }

        // Calculate text dimensions
        if (!currentMode.getName().equals("Logo Only")) {
            if (currentMode.getName().equals("Minimal")) {
                totalWidth = LOGO_SIZE; // Just use logo size for minimal mode
            } else {
                String clientName = "Leapfrog";
                float textWidth = FontUtil.regular_bold24.getStringWidth(clientName);

                if (showVersion.getValue()) {
                    String version = " v" + cachedVersion;
                    textWidth += FontUtil.regular16.getStringWidth(version) * 0.8f;
                }

                if (!currentMode.getName().equals("Text Only")) {
                    totalWidth += spacing.getValue().floatValue();
                }
                totalWidth += textWidth;
            }
        }

        totalWidth += sidePadding * 2;
        totalHeight += verticalPadding * 2;

        setSize(new Vec2d(totalWidth, totalHeight));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        updateCachedValues();

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        // Draw background
        if (showBackground.getValue()) {
            float radius = backgroundRadius.getValue().floatValue();
            float alpha = backgroundOpacity.getValue().floatValue();

            if (useClientColors.getValue()) {
                Color mainColor = Leapfrog.COLOR.getClientColor().getMainColor();
                Color darkColor = new Color(
                        mainColor.getRed() / 5,
                        mainColor.getGreen() / 5,
                        mainColor.getBlue() / 5,
                        Math.min(180, mainColor.getAlpha())
                );
                RenderUtil.drawHUDElement(matrices, x, y, width, height, radius, alpha / 255f);
            } else {
                Color darkColor = new Color(20, 20, 20, backgroundOpacity.getValue().intValue());
                RenderUtil.drawHUDElement(matrices, x, y, width, height, radius, alpha / 255f);
            }
        }

        float currentX = x + 8;
        float centerY = y + height / 2;

        SubMode currentMode = (SubMode) displayMode.getValue();

        // Draw logo
        if (!currentMode.getName().equals("Text Only")) {
            RenderUtil.drawTexturedRect(matrices, LOGO,
                    currentX,
                    centerY - LOGO_SIZE/2,
                    LOGO_SIZE,
                    LOGO_SIZE);
            currentX += LOGO_SIZE + spacing.getValue().floatValue();
        }

        // Draw text
        if (!currentMode.getName().equals("Logo Only")) {
            String displayText = getDisplayText();
            float textHeight = FontUtil.regular24.getFontHeight(displayText);

            if (currentMode.getName().equals("Minimal")) {
                int color = useClientColors.getValue()
                        ? Leapfrog.COLOR.getClientColor().getMainColor().getRGB()
                        : textColor.getValue().getRGB();
                FontUtil.regular24.drawString(matrices, displayText, currentX, centerY - textHeight/2, color);
            } else {
                String clientName = "Leapfrog";
                String version = showVersion.getValue() ? " v" + cachedVersion : "";

                int nameColor = useClientColors.getValue()
                        ? Leapfrog.COLOR.getClientColor().getMainColor().getRGB()
                        : textColor.getValue().getRGB();

                float textY = centerY - textHeight/2;

                // Draw main text
                FontUtil.regular_bold24.drawString(matrices, clientName, currentX, textY, nameColor);

                // Draw version with smaller font and adjusted position
                if (showVersion.getValue()) {
                    float versionX = currentX + FontUtil.regular_bold24.getStringWidth(clientName) - 2;
                    float versionY = textY - FontUtil.regular16.getFontHeight(version) / 3; // Reduced offset
                    FontUtil.regular16.drawString(matrices, version, versionX, versionY, textColor.getValue().getRGB());
                }
            }
        }
    }

    private String getDisplayText() {
        SubMode currentMode = (SubMode) displayMode.getValue();

        if (currentMode.getName().equals("Logo Only")) {
            return "";
        }

        if (currentMode.getName().equals("Minimal")) {
            return "LF";
        }

        return "Leapfrog";
    }
}