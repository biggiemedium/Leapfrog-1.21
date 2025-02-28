package dev.px.leapfrog.Event.Client;

import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Module.Module;

public class ModuleToggleEvent extends Event {

    private Module module;

    public ModuleToggleEvent(Module module) {
        this.module = module;
    }

    public Module getModule() {
        return module;
    }

    public void setModule(Module module) {
        this.module = module;
    }
}
