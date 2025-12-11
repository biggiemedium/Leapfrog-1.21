package dev.px.leapfrog.UI. Hud. Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting. Impl.*;
import dev.px.leapfrog.UI.Hud.API.DummyRenderer;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog. Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util. Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util. Identifier;

import java.awt. Color;

@Element. ElementInterface(
        name = "Watermark",
        description = "Leapfrog Client",
        x = 5,
        y = 5
)
public class WatermarkElement extends Element implements DummyRenderer {

    private final BooleanSetting name = new BooleanSetting("Name", this, true);
    private final BooleanSetting version = new BooleanSetting("Version", this, true);
    private final ModeSetting versionPosition = new ModeSetting("Version Position", this)
            .add(new SubMode("Top"))
            .add(new SubMode("Normal"))
            .setDefault("Top");

    private final BooleanSetting background = new BooleanSetting("Background", this, true);
    private final ColorSetting textColor = new ColorSetting("Text Color", this, new Color(255, 255, 255));

    private static final String CLIENT_NAME = "LeapFrog";
    private static final String CLIENT_VERSION = "v" + Leapfrog.VERSION;

    public WatermarkElement() {
        super();
        updateSize();
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        updateSize();

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        // Render background if enabled
        if (background.getValue()) {
            renderBackground(matrices, x, y, width, height);
        }

        float contentX = x + 4; // Padding from left
        float contentY = y + (height - getContentHeight()) / 2; // Center vertically

        // Get text color
        int color = textColor.getValue().getRGB();

        // Render name and version
        if (name.getValue()) {
            String displayName = CLIENT_NAME;

            if (version.getValue() && versionPosition.getValue().getName().equals("Normal")) {
                // Append version to name
                displayName += " " + CLIENT_VERSION;
            }

            float nameY = contentY;

            // If version is on top, adjust name position down
            if (version.getValue() && versionPosition. getValue().getName().equals("Top")) {
                float versionHeight = FontUtil.regular24.getFontHeight(CLIENT_VERSION) * 0.7f;
                nameY = contentY + versionHeight;
            }

            FontUtil. regular24.drawString(matrices, displayName, contentX, nameY, color);

            // Render version on top if enabled
            if (version.getValue() && versionPosition.getValue().getName().equals("Top")) {
                float nameWidth = FontUtil.regular24.getStringWidth(displayName);
                float versionScale = 0.6f;

                matrices.push();
                matrices.translate(contentX + nameWidth + 2, contentY, 0);
                matrices.scale(versionScale, versionScale, 1.0f);

                Color dimmedColor = new Color(
                        textColor.getValue().getRed(),
                        textColor.getValue().getGreen(),
                        textColor.getValue().getBlue(),
                        180
                );

                FontUtil.regular24.drawString(matrices, CLIENT_VERSION, 0, 0, dimmedColor. getRGB());

                matrices.pop();
            }
        } else if (version.getValue()) {
            // Only render version if name is disabled
            FontUtil.regular24.drawString(matrices, CLIENT_VERSION, contentX, contentY, color);
        }
    }

    @Override
    public void renderDummy(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        // Use the same render logic for dummy
        render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldRenderDummy() {
        // Always show the watermark in edit mode
        return true;
    }

    /**
     * Calculate the height of the content (logo or text, whichever is larger)
     */
    private float getContentHeight() {
        float maxHeight = 0;

        if (name.getValue() || version.getValue()) {
            float textHeight = FontUtil.regular24.getFontHeight(CLIENT_NAME);

            // If version is on top, add extra height
            if (version. getValue() && versionPosition.getValue().getName().equals("Top")) {
                textHeight += FontUtil.regular24.getFontHeight(CLIENT_VERSION) * 0.7f;
            }

            maxHeight = Math. max(maxHeight, textHeight);
        }

        return Math.max(maxHeight, 10); // Minimum height
    }

    /**
     * Update the element size based on content
     */
    private void updateSize() {
        float width = 8; // Base padding (4px on each side)
        float height = getContentHeight() + 8; // Add top and bottom padding

        // Add text width
        if (name.getValue()) {
            String displayName = CLIENT_NAME;

            if (version.getValue() && versionPosition.getValue().getName().equals("Normal")) {
                displayName += " " + CLIENT_VERSION;
            }

            width += FontUtil. regular24.getStringWidth(displayName);

            // Add version width if on top
            if (version.getValue() && versionPosition.getValue().getName().equals("Top")) {
                width += FontUtil.regular24.getStringWidth(CLIENT_VERSION) * 0.6f + 2;
            }
        } else if (version.getValue()) {
            width += FontUtil.regular24.getStringWidth(CLIENT_VERSION);
        }

        // Ensure minimum size
        width = Math.max(width, 50);
        height = Math.max(height, 20);

        setSize(new Vec2d(width, height));
    }
}