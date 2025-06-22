package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

import java.awt.Color;

@Element.ElementInterface(
        name = "Watermark",
        description = "Leapfrog Client",
        x = 5,
        y = 5
)
public class WatermarkElement extends Element {

    private static final Identifier LOGO = Identifier.of("leapfrog", "froggyupscaled.png");
    private static final float LOGO_SIZE = 32.0f;

    // Display Settings
    private final ModeSetting displayMode;
    private final BooleanSetting showVersion = new BooleanSetting("Show Version", this, true);
    private final BooleanSetting useClientColors = new BooleanSetting("Use Client Colors", this, true);

    // Style Settings
    private final NumberSetting spacing = new NumberSetting("Spacing", this, 6, 0, 12, 0.5f);

    // Color Settings
    private final ColorSetting textColor = new ColorSetting("Text Color", this, Color.WHITE);

    // Cache
    private String cachedVersion = "";
    private long lastUpdateTime = 0;

    public WatermarkElement() {
        super();

        this.displayMode = new ModeSetting("Mode", this)
                .add(new SubMode("Full"), new SubMode("Minimal"), new SubMode("Logo Only"), new SubMode("Text Only"))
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

        // Calculate dimensions based on display mode
        switch (displayMode.getValue().getName()) {
            case "Logo Only" -> {
                totalWidth = LOGO_SIZE + sidePadding * 2;
                totalHeight = LOGO_SIZE + verticalPadding * 2;
            }
            case "Text Only" -> {
                String text = getDisplayText();
                totalWidth = getTextWidth(text) + sidePadding * 2;
                totalHeight = Math.max(getTextHeight(text), 20) + verticalPadding * 2;
            }
            case "Minimal" -> {
                String text = getDisplayText();
                totalWidth = LOGO_SIZE + spacing.getValue().floatValue() + getTextWidth(text) + sidePadding * 2;
                totalHeight = Math.max(LOGO_SIZE, getTextHeight(text)) + verticalPadding * 2;
            }
            case "Full" -> {
                String clientName = "Leapfrog";
                float textWidth = getTextWidth(clientName);

                if (showVersion.getValue()) {
                    String version = " v" + cachedVersion;
                    textWidth += getTextWidth(version) * 0.8f;
                }

                totalWidth = LOGO_SIZE + spacing.getValue().floatValue() + textWidth + sidePadding * 2;
                totalHeight = Math.max(LOGO_SIZE, getTextHeight(clientName)) + verticalPadding * 2;
            }
        }

        setSize(new Vec2d(totalWidth, totalHeight));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        updateCachedValues();

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        // Use global background system
        renderBackground(matrices, x, y, width, height);

        float currentX = x + 8;
        float centerY = y + height / 2;

        String modeName = displayMode.getValue().getName();

        // Render logo
        if (!modeName.equals("Text Only")) {
            RenderUtil.drawTexturedRect(matrices, LOGO,
                    currentX,
                    centerY - LOGO_SIZE/2,
                    LOGO_SIZE,
                    LOGO_SIZE);

            if (!modeName.equals("Logo Only")) {
                currentX += LOGO_SIZE + spacing.getValue().floatValue();
            }
        }

        // Render text
        if (!modeName.equals("Logo Only")) {
            renderTextContent(matrices, currentX, centerY, modeName);
        }
    }

    private void renderTextContent(MatrixStack matrices, float x, float centerY, String modeName) {
        switch (modeName) {
            case "Minimal" -> {
                String text = getDisplayText();
                float textHeight = getTextHeight(text);
                int color = getTextColor();
                renderText(matrices, text, x, centerY - textHeight/2, color);
            }
            case "Text Only" -> {
                String text = getDisplayText();
                float textHeight = getTextHeight(text);
                int color = getTextColor();
                renderText(matrices, text, x, centerY - textHeight/2, color);
            }
            case "Full" -> {
                String clientName = "Leapfrog";
                String version = showVersion.getValue() ? " v" + cachedVersion : "";

                float clientTextHeight = getTextHeight(clientName);
                float textY = centerY - clientTextHeight/2;

                // Use client colors for main text if enabled
                int nameColor = useClientColors.getValue()
                        ? Leapfrog.COLOR.getClientColor().getMainColor().getRGB()
                        : textColor.getValue().getRGB();

                // Render main client name
                renderText(matrices, clientName, x, textY, nameColor);

                // Render version with smaller appearance
                if (showVersion.getValue() && !version.isEmpty()) {
                    float versionX = x + getTextWidth(clientName);
                    // Slightly offset version text upward for better visual alignment
                    float versionY = textY - 2;
                    renderText(matrices, version, versionX, versionY, textColor.getValue().getRGB());
                }
            }
        }
    }

    private String getDisplayText() {
        return switch (displayMode.getValue().getName()) {
            case "Logo Only" -> "";
            case "Minimal" -> "LF";
            case "Text Only" -> showVersion.getValue() ? "Leapfrog v" + cachedVersion : "Leapfrog";
            case "Full" -> "Leapfrog";
            default -> "Leapfrog";
        };
    }

    private int getTextColor() {
        return useClientColors.getValue()
                ? Leapfrog.COLOR.getClientColor().getMainColor().getRGB()
                : textColor.getValue().getRGB();
    }
}