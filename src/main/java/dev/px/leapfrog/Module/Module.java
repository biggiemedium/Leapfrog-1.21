package dev.px.leapfrog.Module;

import dev.px.leapfrog.Event.Client.ModuleToggleEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BindSetting;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.Util.ADT.Bind;
import dev.px.leapfrog.Util.Interfaces.MetaData;
import dev.px.leapfrog.Util.Release.Development;
import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.network.packet.Packet;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.List;

/**
 * @author PX
 *
 * TODO:
 * Crystal Aura
 * Hole Snap -> Use Baritone or pathfinding method
 * Chunk Animator
 */
public class Module extends SettingHolder implements Comparable<Module>, MetaData {

    protected String name;
    protected String description;
    private Type type;
    protected BindSetting keybind;
    protected BooleanSetting drawn;

    public Module() {
        super();
        if (this.getClass().isAnnotationPresent(ModuleInterface.class)) {
            ModuleInterface moduleInfo = getModule();
            this.name = moduleInfo.name();
            this.description = moduleInfo.description();
            this.type = moduleInfo.type();
            this.toggled = moduleInfo.toggled();
            this.keybind = new BindSetting("Keybind", this, new Bind(getModule().keyBind()));
            this.drawn = new BooleanSetting("Drawn", this, false);
        } else {
            throw new RuntimeException("No ModuleInterface annotation in class " + this.getClass().getName());
        }
    }

    protected ModuleInterface getModule() {
        return getClass().getAnnotation(ModuleInterface.class);
    }

    @Override
    protected void onEnable() {
    }

    @Override
    protected void onDisable() {
    }


    public void superEnable() {
        Leapfrog.EVENT_BUS.register(this);
        this.settings.stream()
                .filter(value -> value instanceof ModeSetting)
                .forEach(value -> ((ModeSetting) value).getValue().register());

        this.settings.stream()
                .filter(value -> value instanceof BooleanSetting)
                .forEach(value -> {
                    final BooleanSetting booleanValue = (BooleanSetting) value;
                    if (booleanValue.getMode() != null && booleanValue.getValue()) {
                        booleanValue.getMode().register();
                    }
                });

        if (mc.player != null) this.onEnable();
    }

    /**
     * Called when a module gets disabled
     * -> important: whenever you override this method in a subclass
     * keep the super.onDisable()
     */
    public final void superDisable() {
        try {
            Leapfrog.EVENT_BUS.unregister(this);

            this.settings.stream()
                    .filter(value -> value instanceof ModeSetting)
                    .forEach(value -> ((ModeSetting) value).getValue().unregister());

            this.settings.stream()
                    .filter(value -> value instanceof BooleanSetting)
                    .forEach(value -> {
                        final BooleanSetting booleanValue = (BooleanSetting) value;
                        if (booleanValue.getMode() != null) {
                            booleanValue.getMode().unregister();
                        }
                    });

            if (mc.player != null) {
                this.onDisable();
            }
        } catch (IllegalArgumentException ignored) {

        }
    }

    @Override
    public void toggle() {
        this.setToggled(!toggled);
        Leapfrog.EVENT_BUS.post(new ModuleToggleEvent(this));
    }

    @Override
    public void setToggled(boolean toggled) {
        if (this.toggled == toggled) {
            return;
        }

        this.toggled = toggled;
        if (toggled) {
            superEnable();
        } else {
            superDisable();
        }
    }

    public List<Setting<?>> getAllSettings() {
        ArrayList<Setting<?>> allValues = new ArrayList<>();

        this.settings.forEach(value -> {
            List<Setting<?>> subValues = value.getSubValues();

            allValues.add(value);

            if (subValues != null) {
                allValues.addAll(subValues);
            }
        });

        return allValues;
    }

    public void sendPacket(Packet<?> packet) {
        if (mc.getNetworkHandler() == null) return;
        mc.getNetworkHandler().sendPacket(packet);
    }

    public void sendSequencedPacket(SequencedPacketCreator packetCreator) {
        if (mc.getNetworkHandler() == null || mc.world == null) return;
        try (PendingUpdateManager pendingUpdateManager = mc.world.getPendingUpdateManager().incrementSequence();) {
            int i = pendingUpdateManager.getSequence();
            mc.getNetworkHandler().sendPacket(packetCreator.predict(i));
        }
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

    public BooleanSetting getDrawn() {
        return drawn;
    }

    public void setDrawn(boolean drawn) {
        this.drawn.setValue(drawn);
    }

    @Override
    public int compareTo(Module other) {
        boolean thisIsDeveloper = this.getClass().isAnnotationPresent(Development.class);
        boolean otherIsDeveloper = other.getClass().isAnnotationPresent(Development.class);
        if (thisIsDeveloper == otherIsDeveloper) {
            return this.name.compareTo(other.name);
        }
        if (thisIsDeveloper) {
            return -1;
        }
        return 1;
    }

    @Override
    public String getMetaData() {
        return "";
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