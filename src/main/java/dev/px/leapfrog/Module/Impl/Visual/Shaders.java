package dev.px.leapfrog.Module.Impl.Visual;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Render.Shaders.API.ShaderEffect;

import java.awt.*;

@Module.ModuleInterface(name = "Shaders", type = Type.Visual, description = "Adds effects to items")
public class Shaders extends Module {

    private final BooleanSetting items = new BooleanSetting("Items", this, true);
    private final BooleanSetting crystals = new BooleanSetting("Crystals", this, true);
    private final BooleanSetting players = new BooleanSetting("Players", this, true);

    private final ModeSetting mode = new ModeSetting("Shader Mode", this)
            .add(new SubMode("Outline"))
            .add(new SubMode("Galaxy"))
            .add(new SubMode("Rainbow"))
            .setDefault("Outline");

    private final ColorSetting primaryColor = new ColorSetting("Primary Color", this, Color.WHITE);
    private final ColorSetting secondaryColor = new ColorSetting("Secondary Color", this, new Color(255, 128, 0));

    private final NumberSetting quality = new NumberSetting("Quality", this, 3, 1, 10, 1);
    private final NumberSetting lineWidth = new NumberSetting("Line Width", this, 2, 1, 5, 1);
    private final NumberSetting alpha = new NumberSetting("Alpha", this, 1.0f, 0.1f, 1.0f, 0.1f);

    /**
     * Creates a new Shaders module
     */
    public Shaders() {

    }

    /**
     * Gets the currently selected shader name
     */
    public String getSelectedShader() {
        return mode.getValue().getName();
    }

    /**
     * Gets whether shaders should be applied to items
     */
    public boolean shouldApplyToItems() {
        return items.getValue();
    }

    /**
     * Gets whether shaders should be applied to crystals
     */
    public boolean shouldApplyToCrystals() {
        return crystals.getValue();
    }

    /**
     * Gets whether shaders should be applied to players
     */
    public boolean shouldApplyToPlayers() {
        return players.getValue();
    }

    /**
     * Updates the current shader with the module's settings
     */
    public void updateShaderSettings() {
        ShaderEffect shader = Leapfrog.SHADER.getShaderByName(getSelectedShader());
        if (shader != null && shader.isLoaded()) {
            shader.setPrimaryColor(primaryColor.getValue());
            shader.setSecondaryColor(secondaryColor.getValue());
            shader.setQuality(quality.getValue().intValue());
            shader.setLineWidth(lineWidth.getValue().intValue());
            shader.setAlpha(alpha.getValue().floatValue());
        }
    }
}