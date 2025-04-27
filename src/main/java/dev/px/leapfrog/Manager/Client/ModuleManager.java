package dev.px.leapfrog.Manager.Client;

import java.util.ArrayList;
import java.util.Collection;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Combat.*;
import dev.px.leapfrog.Module.Impl.Exploit.AntiBindingCurse;
import dev.px.leapfrog.Module.Impl.Exploit.ExtendedFirework;
import dev.px.leapfrog.Module.Impl.Exploit.PortalAdjustments;
import dev.px.leapfrog.Module.Impl.Exploit.RotationAdjustments;
import dev.px.leapfrog.Module.Impl.Movement.*;
import dev.px.leapfrog.Module.Impl.Utility.AntiAFK;
import dev.px.leapfrog.Module.Impl.Utility.MiddleClick;
import dev.px.leapfrog.Module.Impl.Utility.XCarry;
import dev.px.leapfrog.Module.Impl.Visual.*;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.Util.Release.Release;

public class ModuleManager extends ArrayList<Module> {

    public ModuleManager() {

        // Combat
        register(new AutoArmor());
        register(new AutoTotem());
        register(new TestModule());
        register(new AutoXP());
        register(new Velocity());

        // Exploit
        register(new AntiBindingCurse());
        register(new ExtendedFirework());
        register(new PortalAdjustments());
        register(new RotationAdjustments());

        // Movement
        register(new Anchor());
        register(new AntiAim());
        register(new AntiFall());
        register(new ElytraRecast());
        register(new GuiMove());
        register(new Jesus());
        register(new NoSlow());
        register(new Sprint());

        // Utility
        register(new AntiAFK());
        //register(new AutoGG());
        register(new MiddleClick());
        register(new XCarry());

        // Visual
        //register(new BeaconRange());
        register(new BlockOverlay());
        register(new BreakOverlay());
        register(new Chams());
        register(new ChatAdjustments());
        register(new ESP());
        register(new FakePlayer());
        register(new HoleESP());
        register(new RenderAdjustments());
        register(new ViewModel());
    }

    public void register(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("Module cannot be null.");
        }

        if (this.stream().anyMatch(m -> m.getName().equalsIgnoreCase(module.getName()))) {
            throw new IllegalArgumentException("Module already registered: " + module.getName());
        }

        if (Leapfrog.RELEASE == Release.RELEASE) {
            if (module.getClass().isAnnotationPresent(Development.class)) {
                Leapfrog.LOGGER.info("Skipping development module: " + module.getName());
                return;
            }
        }

        this.add(module);
        Leapfrog.LOGGER.info("Registered module: " + module.getName());
    }

    public Module getModuleByName(String name) {
        for (Module m : this) {
            if (m.getName().equals(name)) {
                return m;
            }
        }
        return null;
    }

    public ArrayList<Module> getModuleByType(Type type) {
        ArrayList<Module> module = new ArrayList<>();
        this.forEach(m -> {
            if (m.getType() == type) {
                module.add(m);
            }
        });
        return module;
    }

    public <T extends Module> Module getModule(Class<T> clazz) {
        return this.stream()
                .filter(module -> module.getClass() == clazz)
                .findFirst()
                .orElse(null);
    }

    public <T extends Module> T getModuleByClass(Class<T> clazz) {
        for (Module module : this) {
            if (!clazz.isInstance(module)) continue;
            return (T) module;
        }
        return null;
    }

    public boolean isModuleToggled(Class module) {
        Module mod = this.stream().filter(m -> m.getClass() == module).findFirst().orElse(null);
        return mod != null && mod.isToggled();
    }

    public Collection<Module> getAllModules() {
        return this;
    }
}
