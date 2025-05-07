package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Visuals.ShaderManager;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Release.Beta;

import java.awt.*;

/**
 * Renders shaders over entities, items, and more creating interesting effects
 * @see dev.px.leapfrog.mixin.Render.MixinWorldRenderer
 */
@Beta
@Module.ModuleInterface(name = "Shaders", type = Type.Visual, description = "Adds effects to items")
public class Shaders extends Module {


    private final BooleanSetting items = new BooleanSetting("Items", this, true);
    private final BooleanSetting crystals = new BooleanSetting("Crystals", this, true);
    private final BooleanSetting players = new BooleanSetting("Players", this, true);

    private final ModeSetting mode = new ModeSetting("Shader Mode", this)
            .add(new SubMode("Outline"))
            .setDefault("Outline");

    private final ColorSetting primaryColor = new ColorSetting("Primary Color", this, Color.WHITE);
    private final ColorSetting secondaryColor = new ColorSetting("Secondary Color", this, new Color(255, 128, 0));

    private final NumberSetting lineWidth = new NumberSetting("Line Width", this, 3.0f, 1.0f, 10.0f, 0.5f);
    private final NumberSetting quality = new NumberSetting("Quality", this, 3.0f, 1.0f, 10.0f, 1.0f);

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
     * Gets the primary color
     */
    public Color getPrimaryColor() {
        return primaryColor.getValue();
    }

    /**
     * Gets the secondary color
     */
    public Color getSecondaryColor() {
        return secondaryColor.getValue();
    }
}