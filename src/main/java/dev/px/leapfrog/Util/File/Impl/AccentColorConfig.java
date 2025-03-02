package dev.px.leapfrog.Util.File.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.File.File;

public class AccentColorConfig extends File {

    public AccentColorConfig() {
        super("AccentColor", "UI");
    }

    @Override
    public void save() {
        writeValue("Accent Color", Leapfrog.COLOR.getClientColor().getName());
    }

    @Override
    public void load() {
        Leapfrog.COLOR.setClientColor(Leapfrog.COLOR.getAccentColorByName(readString("Accent Color", "Tenacity")));
    }
}
