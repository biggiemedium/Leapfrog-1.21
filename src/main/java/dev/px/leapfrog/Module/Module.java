package dev.px.leapfrog.Module;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BindSetting;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Util.ADT.Bind;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Interfaces.Feature;
import net.minecraft.network.packet.Packet;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.List;

public class Module implements Comparable<Module>, Global, Feature {

    protected String name;
    protected String description;
    protected boolean toggled;
    private Type type;

    public List<Setting<?>> settings = new ArrayList<>();
    protected BindSetting keybind = new BindSetting("Keybind", this, new Bind(-1));

    public Module() {
        if (this.getClass().isAnnotationPresent(ModuleInterface.class)) {
            ModuleInterface moduleInfo = getModule();
            this.name = moduleInfo.name();
            this.description = moduleInfo.description();
            this.type = moduleInfo.type();
            this.toggled = moduleInfo.toggled();
            this.keybind.setValue(new Bind(getModule().keyBind()));
            this.settings.add(keybind);
        } else {
            throw new RuntimeException("No ModuleInterface annotation in class " + this.getClass().getName());
        }
    }

    protected ModuleInterface getModule() {
        return getClass().getAnnotation(ModuleInterface.class);
    }

    public void enable() {
        Leapfrog.EVENT_BUS.register(this);

        if(mc.player != null) {
            this.onEnable();
        }
    }

    public void disable() {
        Leapfrog.EVENT_BUS.unregister(this);

        if(mc.player != null) {
            this.onDisable();
        }
    }

    protected void onEnable() {
        // Override in subclasses for module-specific behavior
    }

    protected void onDisable() {
        // Override in subclasses for module-specific behavior
    }

    public void toggle() {
        this.toggled = !this.toggled;

        if(this.toggled) {
            this.enable();
        } else {
            this.disable();
        }
    }

    public void setToggled(boolean state) {
        this.toggled = state;
        if(this.toggled) {
            this.enable();
        } else {
            this.disable();
        }
    }

    protected <T> Setting<T> create(Setting<T> hudSetting) {
        this.settings.add(hudSetting);
        return hudSetting;
    }

    protected void sendPacket(Packet<?> packet) {
        if (mc.getNetworkHandler() == null) return;

        mc.getNetworkHandler().sendPacket(packet);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isToggled() {
        return toggled;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public Setting<Bind> getKeybind() {
        return keybind;
    }


    public List<Setting<?>> getSettings() {
        return settings;
    }

    @Override
    public int compareTo(Module other) {
        return this.name.compareTo(other.name);
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface ModuleInterface {

        String name();

        String description() default "No description...";

        int keyBind() default -1;

        boolean toggled() default false;

        Type type();
    }
}
