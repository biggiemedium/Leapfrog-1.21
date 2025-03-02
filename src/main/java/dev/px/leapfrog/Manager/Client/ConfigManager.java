package dev.px.leapfrog.Manager.Client;



import dev.px.leapfrog.Util.File.Config;
import dev.px.leapfrog.Util.File.File;
import dev.px.leapfrog.Util.File.Impl.GUIConfig;

import java.util.ArrayList;
import java.util.HashMap;

public class ConfigManager extends ArrayList<File> {

    private ArrayList<Config> configs;

    public ConfigManager() {
        configs = new ArrayList<>();

        register(new GUIConfig());
    }

    public void createConfig(String name) {
        Config c = new Config(name);
        this.configs.add(c);
        c.save();
    }

    public void loadConfig(String name) {
        for(Config c : configs) {
            if(c.getName().equalsIgnoreCase(name)) {
                c.load();
            }
        }
    }

    public void register(File file) {
        this.add(file);
    }

    public void load() {
        for(File f : this) {
            f.load();
        }
    }

    public void save() {
        for(File f : this) {
            f.save();
        }
    }


}
