package dev.px.leapfrog.Manager.Client;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.File.Impl.AccentColorConfig;
import dev.px.leapfrog.Util.File.Impl.ElementConfig;
import dev.px.leapfrog.Util.File.Impl.GUIConfig;
import dev.px.leapfrog.Util.File.File;
import dev.px.leapfrog.Util.File.Impl.ModuleConfig;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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
    }

    /**
     * @see dev.px.leapfrog.mixin.MixinMinecraftClient#saveConfigs(CallbackInfo) 
     */
    public void saveAll() {
        configs.forEach(File::save);
    }

    @SuppressWarnings("unchecked")
    public <T extends File> T getConfig(Class<T> configClass) {
        return (T) configs.stream()
                .filter(config -> configClass.isInstance(config))
                .findFirst()
                .orElse(null);
    }
}