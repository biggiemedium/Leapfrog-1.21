package dev.px.leapfrog.Module.Impl.Movement;

import dev.px.leapfrog.Module.Impl.Movement.guimove.*;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;

/**
 * GuiMove module allows player movement while GUIs are open
 */
@Module.ModuleInterface(name = "Gui Move", type = Type.Movement)
public class GuiMove extends Module {

    public GuiMove() {
    }

    private final BooleanSetting rotateOnArrows = new BooleanSetting("RotateOnArrows", this, true);
    private final BooleanSetting sneakEnabled = new BooleanSetting("Sneak", this, false);

    public final ModeSetting mode = new ModeSetting("Mode", this)
            .add(new StandardGuiMove("Standard", this))
            .add(new StrictGuiMove("NCP Strict", this))
            .add(new GrimGuiMove("Grim", this))
            .add(new DelayGuiMove("Delay", this))
            .setDefault("Standard");

    /**
     * Gets whether rotation using arrow keys is enabled
     * @return true if arrow key rotation is enabled
     */
    public boolean isRotateOnArrows() {
        return rotateOnArrows.getValue();
    }

    /**
     * Gets whether sneak key should be processed
     * @return true if sneak is enabled
     */
    public boolean isSneakEnabled() {
        return sneakEnabled.getValue();
    }
}