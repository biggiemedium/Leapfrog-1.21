package dev.px.leapfrog.Manager.Client;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.File.Impl.AccentColorConfig;
import dev.px.leapfrog.Util.File.Impl.ElementConfig;
import dev.px.leapfrog.Util.File.Impl.GUIConfig;
import dev.px.leapfrog.Util.File.File;
import dev.px.leapfrog.Util.File.Impl.ModuleConfig;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {
    private final List<File> configs = new ArrayList<>();

    public ConfigManager() {
        register(new GUIConfig());
        register(new AccentColorConfig());
        register(new ModuleConfig());
        register(new ElementConfig());

        loadAll();
    }

    public void register(File config) {
        configs.add(config);
    }

    public void loadAll() {
        configs.forEach(File::load);
        fixToggledState();
    }

    public void saveAll() {
        configs.forEach(File::save);
    }

    private void fixToggledState() {
        try {
            Leapfrog.MODULE.forEach(module -> {
                Leapfrog.EVENT_BUS.unregister(module);
                if (module.isToggled()) {
                    Leapfrog.EVENT_BUS.register(module);
                }
            });

            Leapfrog.ELEMENT.forEach(element -> {
                Leapfrog.EVENT_BUS.unregister(element);
                if (element.isToggled()) {
                    Leapfrog.EVENT_BUS.register(element);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public <T extends File> T getConfig(Class<T> configClass) {
        return (T) configs.stream()
                .filter(config -> configClass.isInstance(config))
                .findFirst()
                .orElse(null);
    }
}