package dev.px.leapfrog.Manager.Client;

import dev.px.leapfrog.Util.File.Impl.*;
import dev.px.leapfrog.Util.File.File;
import dev.px.leapfrog.Util.File.ConfigFactory;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ConfigManager {

    private final List<File> configs = new ArrayList<>();
    private final ConfigFactory factory = new ConfigFactory();

    public ConfigManager() {
        register(new CSGOGUIConfig());
        register(new DropdownGUIConfig());
        register(new AccentColorConfig());
        register(new ModuleConfig());
        register(new ElementConfig());
        register(new ElementSettingsConfig());
        register(new SessionConfig());
        register(new AccountConfig());
        register(new StashConfig());
        register(new SocialConfig());
        register(new NotificationConfig());
        register(new TreeGUIConfig());

        loadAll();
    }

    public void register(File config) {
        configs.add(config);
    }

    /**
     * Creates a new config file on the fly using the factory
     */
    public <T extends File> T createConfig(String fileName, String directory, Class<T> configType) {
        T config = factory.createConfig(fileName, directory, configType);
        if (config != null) {
            register(config);
            config.load();
        }
        return config;
    }

    /**
     * Creates a config with a custom supplier for more complex initialization
     */
    public <T extends File> T createConfig(Supplier<T> configSupplier) {
        T config = configSupplier.get();
        if (config != null) {
            register(config);
            config.load();
        }
        return config;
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

    public <T extends File> T getConfig(Supplier<Class<T>> configClass) {
        return (T) configs.stream()
                .filter(config -> configClass.get().isInstance(config))
                .findFirst()
                .orElse(null);
    }

    /**
     * Removes a config from the manager
     */
    public boolean removeConfig(Class<? extends File> configClass) {
        return configs.removeIf(config -> configClass.isInstance(config));
    }

    /**
     * Checks if a config type is already registered
     */
    public boolean hasConfig(Class<? extends File> configClass) {
        return configs.stream().anyMatch(config -> configClass.isInstance(config));
    }
}