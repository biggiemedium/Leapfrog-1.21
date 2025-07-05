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

    public WatermarkElement() {
        super();
    }

    private BooleanSetting logo = new BooleanSetting("Logo", this, true); // PNG no background with block logo so account for colors
    private BooleanSetting name = new BooleanSetting("Name", this, true);
    private BooleanSetting version = new BooleanSetting("Version", this, true);
    private ModeSetting versionPosition = new ModeSetting("Version Position", this)
            .add(new SubMode("Top")) // smaller text at the top right of the name text
            .add(new SubMode("Normal")) // adds on to existing text -> Name + Version
            .setDefault("Top");

    private BooleanSetting background = new BooleanSetting("Background", this, false);
    private BooleanSetting clientColorText = new BooleanSetting("Client Color Text", this, false,
            () -> background.getValue()); // hideIf -> background = true

    private static final Identifier LOGO = Identifier.of("leapfrog", "images/blackfrogborder.png");
    private static final float LOGO_SIZE = 32.0f; // we need a way to scale this with settings


    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        if(background.getValue()) {
            renderBackground(matrices, x, y, width, height);
        }

        if(logo.getValue()) {

        }

        if(name.getValue()) {
            if(background.getValue()) {
                renderText(matrices, "LeapFrog", x, y, -1); // white text if background is true -> background already has client colors it will cause confusion
            } else {

            }
        }
        if(version.getValue()) {
            switch (versionPosition.getValue().getName()) {

            }
        }
    }


}