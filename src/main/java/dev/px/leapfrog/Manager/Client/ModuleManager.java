package dev.px.leapfrog.Manager.Client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Combat.*;
import dev.px.leapfrog.Module.Impl.Exploit.*;
import dev.px.leapfrog.Module.Impl.Movement.*;
import dev.px.leapfrog.Module.Impl.Utility.*;
import dev.px.leapfrog.Module.Impl.Visual.*;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Util.Release.Development;

/**
 * Manager responsible for registering and accessing modules
 * Provides efficient lookup methods for modules by name, type, or class
 */
public class ModuleManager extends ArrayList<Module> {

    public ModuleManager() {

        // Combat
        register(new AutoArmor());
        register(new AutoTotem());
        register(new AutoTrap());
        register(new TestModule());
        register(new AutoXP());
        register(new BedAura());
        register(new Burrow());
        register(new Criticals());
        register(new CrystalAura());
        register(new KillAura());
        register(new Reach());
        register(new SelfTrap());
        register(new Surround());
        register(new Velocity());

        // Exploit
        register(new AntiGhostBlock());
        register(new AntiHunger());
        register(new BaseFinder());
        register(new Disabler());
        register(new ExtendedFirework());
        register(new FastMine());
        register(new Hitboxes());
        register(new MountBypass());
        register(new NewChunks());
        register(new Phase());
        register(new PingSpoof());
        register(new PortalAdjustments());
        register(new RotationAdjustments());

        // Movement
        register(new Anchor());
        register(new AntiAim());
        register(new AntiFall());
        register(new AutoWalk());
        register(new BoatFly());
        register(new ElytraFly());
        register(new ElytraRecast());
        register(new Flight());
        register(new GuiMove());
        register(new Jesus());
        register(new NoSlow());
        register(new ReverseStep());
        register(new RotationLock());
        register(new Scaffold());
        register(new Speed());
        register(new WallClimb());
        register(new Step());
        register(new Sprint());
        register(new Strafe());
        register(new TickShift());

        // Utility
        register(new AntiAFK());
        register(new AntiSound());
        register(new AutoFish());
        //register(new AutoGG());
        register(new DeathAdjustments());
        register(new AutoSign());
        register(new AutoTool());
        register(new ChestSwap());
        register(new FarmAdjustments());
        register(new FastDrop());
        register(new JoinMessages());
        register(new MiddleClick());
        register(new NoSoundLag());
        register(new StashFinder());
        register(new XCarry());

        // Visual
        register(new DebugInfo());
        register(new BeaconRange());
        register(new BlockOverlay());
        register(new BreakOverlay());
        register(new Chams());
        register(new ChatAdjustments());
        register(new CityESP());
        register(new ESP());
        register(new FakePlayer());
        register(new FreeCam());
        register(new FreeLook());
        register(new HoleESP());
        register(new NameTags());
        register(new PortalESP());
        register(new RenderAdjustments());
        register(new Shaders());
        register(new ShulkerViewer());
        register(new StorageESP());
        register(new ViewModel());

        // alphabetical unless development module
        this.sort((m1, m2) -> {
            boolean m1Dev = m1.getClass().isAnnotationPresent(Development.class);
            boolean m2Dev = m2.getClass().isAnnotationPresent(Development.class);

            if (m1Dev && !m2Dev) return -1;
            if (!m1Dev && m2Dev) return 1;
            return m1.getName().compareTo(m2.getName());
        });
    }

    /**
     * Registers a module to the manager
     * @param module The module to register
     */
    public void register(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("Module cannot be null.");
        }

        if (this.stream().anyMatch(m -> m.getName().equalsIgnoreCase(module.getName()))) {
            throw new IllegalArgumentException("Module already registered: " + module.getName());
        }


        if (!Leapfrog.RELEASE.shouldLoad(module.getClass())) {
            Leapfrog.LOGGER.info("Skipping unreleased module: " + module.getName());
            return;

        }

        this.add(module);
        Leapfrog.LOGGER.info("Registered module: " + module.getName());
    }


    /**
     * use by LeapFrog.MODULE.getModuleByName(() -> "Name")
     *
     * @param name
     * @return Module or else null
     */
    public Module getModuleByName(Supplier<String> name) {
        return this.stream()
                .filter(module -> module.getName().equalsIgnoreCase(name.get()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets all modules of a specific type.
     * @param type The type of modules to filter by
     * @return A list of modules matching the specified type
     */
    public ArrayList<Module> getModuleByType(Type type) {
        ArrayList<Module> module = new ArrayList<>();
        this.forEach(m -> {
            if (m.getType() == type) {
                module.add(m);
            }
        });
        return module;
    }

    /**
     * Gets all modules of a specific type from a supplier.
     * @param type The supplier of the module type to filter by
     * @return A list of modules matching the specified type
     */
    public ArrayList<Module> getModuleByType(Supplier<Type> type) {
        return this.stream()
                .filter(module -> module.getType() == type.get())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets a module by its class
     * @param <T> The type of module
     * @param clazz The class of the module
     * @return The module instance cast to the proper type, or null if not found
     */
    public <T extends Module> Module getModule(Class<T> clazz) {
        return this.stream()
                .filter(module -> module.getClass() == clazz)
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets a module by its class from a supplier.
     * @param <T> The type of module
     * @param clazz The supplier of the module class
     * @return The module instance cast to the proper type, or null if not found
     */
    public <T extends Module> Module getModule(Supplier<Class<T>> clazz) {
        return this.stream()
                .filter(module -> module.getClass() == clazz.get())
                .findFirst()
                .orElse(null);
    }

    /**
     * Checks if a module is toggled by its class
     * @param module The class of the module
     * @return True if the module is toggled, false otherwise
     */
    public boolean isModuleToggled(Class module) {
        Module mod = this.stream().filter(m -> m.getClass() == module).findFirst().orElse(null);
        return mod != null && mod.isToggled();
    }

    /**
     * Checks if a module is toggled by its class from a supplier.
     * @param module The supplier of the module class
     * @return True if the module is toggled, false otherwise
     */
    public boolean isModuleToggled(Supplier<Class> module) {
        Module mod = this.stream()
                .filter(m -> m.getClass() == module.get())
                .findFirst()
                .orElse(null);
        return mod != null && mod.isToggled();
    }

    /**
     * Gets all registered modules
     * @return Collection of all modules
     */
    public Collection<Module> getAllModules() {
        return this;
    }

    /**
     * Gets the number of registered modules
     * @return The module count
     */
    public int size() {
        return this.size();
    }
}
