package dev.px.leapfrog.Manager.Client;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Client.ModuleToggleEvent;
import dev.px.leapfrog.Event.Game.KeyPressEvent;
import dev.px.leapfrog.Event.Player.PlayerDeathEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.UI.GUI.CSGOGUI.CSGOGUI;
import dev.px.leapfrog.UI.GUI.DropdownGUI.DropdownGUI;
import dev.px.leapfrog.UI.Notification.Notification;
import dev.px.leapfrog.UI.Notification.NotificationType;
import dev.px.leapfrog.UI.TestNanoVG;
import dev.px.leapfrog.Util.Global;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.profiling.jfr.event.PacketReceivedEvent;
import org.lwjgl.glfw.GLFW;

import java.awt.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventManager implements Global {

    public EventManager() {
        Leapfrog.EVENT_BUS.register(this);
    }

    public CSGOGUI CSGOGUI = new CSGOGUI();
    private DropdownGUI DROPDOWNGUI = new DropdownGUI();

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

        if(event.getKey() == GLFW.GLFW_KEY_RIGHT_CONTROL) {
            mc.setScreen(new TestNanoVG());
        }
        if(event.getKey() == GLFW.GLFW_KEY_COMMA) {
            mc.setScreen(DROPDOWNGUI);
        }
    }

    @Subscribe
    public void onToggle(ModuleToggleEvent event) {
        //if(event.getModule().isToggled()) {
        //    Leapfrog.NOTIFICATION.show(event.getModule().getName() + " Enabled", event.getModule().getName() + " has been toggled", NotificationType.SUCCESS, 3_000);
        //} else {
        //    Leapfrog.NOTIFICATION.show(event.getModule().getName() + " Disabled", event.getModule().getName() + " has been toggled", NotificationType.ERROR, 3_000);
        //}
    }

    @Subscribe
    public void onUpdate(PlayerTickEvent event) {
        if(isNullCheck()) return;

        for(PlayerEntity e : mc.world.getPlayers()) {
            if(e.isDead() || e.getHealth() == 0) {
                Leapfrog.EVENT_BUS.post(new PlayerDeathEvent(e));
            }
        }

    }

}
