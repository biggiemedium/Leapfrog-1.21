package dev.px.leapfrog.Util.File;

import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.File.Impl.AccentColorConfig;
import dev.px.leapfrog.Util.File.Impl.ElementConfig;
import dev.px.leapfrog.Util.File.Impl.ModuleConfig;

import java.util.ArrayList;

public class Config extends ArrayList<File> {

    private String name;

    public Config(String name) {
        this.name = name;

        this.add(new ModuleConfig(name));
        this.add(new AccentColorConfig());
        this.add(new ElementConfig());
    }

    public void save() {
        for(File f : this) {
            f.save();
        }
    }

    public void load() {
        for(File f : this) {
            f.load();
        }
    }

    public String getName() {
        return name;
    }
}
