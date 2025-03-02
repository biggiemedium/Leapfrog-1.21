package dev.px.leapfrog.Manager.Client;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Client.ModuleToggleEvent;
import dev.px.leapfrog.Event.Game.KeyPressEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.UI.GUI.CSGOGUI.CSGOGUI;
import dev.px.leapfrog.UI.Notification.Notification;
import dev.px.leapfrog.Util.Global;
import net.minecraft.text.Text;
import net.minecraft.util.profiling.jfr.event.PacketReceivedEvent;
import org.lwjgl.glfw.GLFW;

public class EventManager implements Global {

    public EventManager() {
        Leapfrog.EVENT_BUS.register(this);
    }

    public CSGOGUI CSGOGUI = new CSGOGUI();

    @Subscribe
    public void onKeyPress(KeyPressEvent event) {

        if(mc.currentScreen == null) {
            for (Module m : Leapfrog.MODULE.getAllModules()) {
                if (m.getKeybind().getValue().getBind() == event.getKey()) {
                    m.toggle();
                }
            }
        }

        if(event.getKey() == GLFW.GLFW_KEY_RIGHT_ALT) {
            mc.setScreen(CSGOGUI);
        }

        if(event.getKey() == GLFW.GLFW_KEY_O) {
            Leapfrog.CONFIG.createConfig("PX");
        }
        if(event.getKey() == GLFW.GLFW_KEY_P) {
            Leapfrog.CONFIG.loadConfig("PX");
        }
    }

    @Subscribe
    public void onToggle(ModuleToggleEvent event) {
        Leapfrog.NOTIFICATION.info("Test", "WE ARE TESTING RN", 5_000);
    }
}
