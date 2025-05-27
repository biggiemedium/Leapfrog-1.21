package dev.px.leapfrog.Util.File.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.File.File;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;

public class CSGOGUIConfig extends File {

    public CSGOGUIConfig() {
        super("GUI", "UI");
    }

    @Override
    public void save() {
        if(Leapfrog.EVENT.CSGOGUI != null) {
            writeValue("x", Leapfrog.EVENT.CSGOGUI.getMaster().getPosition().x);
            writeValue("y", Leapfrog.EVENT.CSGOGUI.getMaster().getPosition().y);
        }
    }

    @Override
    public void load() {
        Leapfrog.EVENT.CSGOGUI.getMaster().setPosition(
                new Vec2d(
                        readDouble("x", Leapfrog.EVENT.CSGOGUI.getMaster().getPosition().x),
                        readDouble("y", Leapfrog.EVENT.CSGOGUI.getMaster().getPosition().y))
        );


    }
}