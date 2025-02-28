package dev.px.leapfrog.Module;

import dev.px.leapfrog.Event.Client.ModuleToggleEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BindSetting;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.Util.ADT.Bind;
import dev.px.leapfrog.Util.Interfaces.Feature;
import net.minecraft.network.packet.Packet;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author PX
 */
public class Module extends SettingHolder implements Comparable<Module>, Feature {

    protected String name;
    protected String description;
    private Type type;
    protected BindSetting keybind;
    private boolean drawn;

    public Module() {
        super();
        if (this.getClass().isAnnotationPresent(ModuleInterface.class)) {
            ModuleInterface moduleInfo = getModule();
            this.name = moduleInfo.name();
            this.description = moduleInfo.description();
            this.type = moduleInfo.type();
            this.toggled = moduleInfo.toggled();
            this.keybind = new BindSetting("Keybind", this, new Bind(getModule().keyBind()));
        } else {
            throw new RuntimeException("No ModuleInterface annotation in class " + this.getClass().getName());
        }
    }

    protected ModuleInterface getModule() {
        return getClass().getAnnotation(ModuleInterface.class);
    }

    @Override
    protected void onEnable() {
        Leapfrog.EVENT_BUS.register(this);
    }

    @Override
    protected void onDisable() {
        Leapfrog.EVENT_BUS.unregister(this);

    }

    @Override
    public void toggle() {
        super.toggle();
        Leapfrog.EVENT_BUS.post(new ModuleToggleEvent(this));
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

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public BindSetting getKeybind() {
        return keybind;
    }

    public boolean isDrawn() {
        return drawn;
    }

    public void setDrawn(boolean drawn) {
        this.drawn = drawn;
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
        boolean drawn() default false;
    }
}