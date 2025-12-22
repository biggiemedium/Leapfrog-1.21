package dev.px.leapfrog.Util.File;

import dev.px.leapfrog.Util.File.Impl.*;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

public class ConfigFactory {

    private final Map<Class<? extends File>, BiFunction<String, String, ? extends File>> constructors = new HashMap<>();

    public ConfigFactory() {
        registerDefaultConstructors();
    }

    private void registerDefaultConstructors() {
        constructors.put(CSGOGUIConfig.class, (name, dir) -> new CSGOGUIConfig());
        constructors.put(DropdownGUIConfig.class, (name, dir) -> new DropdownGUIConfig());
        constructors.put(AccentColorConfig.class, (name, dir) -> new AccentColorConfig());
        constructors.put(ModuleConfig.class, (name, dir) -> new ModuleConfig());
        constructors.put(ElementConfig.class, (name, dir) -> new ElementConfig());
        constructors.put(ElementSettingsConfig.class, (name, dir) -> new ElementSettingsConfig());
        constructors.put(SessionConfig.class, (name, dir) -> new SessionConfig());
        constructors.put(AccountConfig.class, (name, dir) -> new AccountConfig());
        constructors.put(SocialConfig.class, (name, dir) -> new SocialConfig());
    }

    /**
     * Registers a custom constructor for a config type
     */
    public <T extends File> void registerConstructor(Class<T> configClass, BiFunction<String, String, T> constructor) {
        constructors.put(configClass, constructor);
    }

    /**
     * Creates a config instance using reflection or registered constructors
     */
    @SuppressWarnings("unchecked")
    public <T extends File> T createConfig(String fileName, String directory, Class<T> configType) {
        BiFunction<String, String, ? extends File> constructor = constructors.get(configType);

        if (constructor != null) {
            return (T) constructor.apply(fileName, directory);
        }

        try {
            Constructor<T> defaultConstructor = configType.getDeclaredConstructor(String.class, String.class);
            defaultConstructor.setAccessible(true);
            return defaultConstructor.newInstance(fileName, directory);
        } catch (Exception e) {
            try {
                Constructor<T> noArgsConstructor = configType.getDeclaredConstructor();
                noArgsConstructor.setAccessible(true);
                return noArgsConstructor.newInstance();
            } catch (Exception ex) {
                System.err.println("Failed to create config of type: " + configType.getSimpleName());
                ex.printStackTrace();
                return null;
            }
        }
    }
}