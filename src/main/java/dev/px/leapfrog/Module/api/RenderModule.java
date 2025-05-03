package dev.px.leapfrog.Module.api;

import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Setting.Setting;

import java.awt.*;

public class RenderModule extends Module {

    public RenderModule() {
        super();
    }

    protected ModeSetting colorMode = new ModeSetting("Color Mode", this)
            .add(new SubMode("Client"))
            .add(new SubMode("Custom"))
            .setDefault("Custom");
    protected ColorSetting color = new ColorSetting("Color", this, new Color(255, 255, 255),
            () -> !colorMode.getValue().getName().equalsIgnoreCase("Custom"));

}
