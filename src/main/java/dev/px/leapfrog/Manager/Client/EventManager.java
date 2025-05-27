package dev.px.leapfrog.Manager.Client;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Game.KeyPressEvent;
import dev.px.leapfrog.Event.Player.PlayerDeathEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.UI.GUI.CSGOGUI.CSGOGUI;
import dev.px.leapfrog.UI.GUI.DropdownGUI.DropdownGUI;
import dev.px.leapfrog.Util.Global;
import net.minecraft.client.Keyboard;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;


/**
 * Manages client events and GUI interactions
 */
public class EventManager implements Global {

    public final CSGOGUI CSGOGUI;
    public final DropdownGUI DROPDOWNGUI;


    /**
     * Creates and initializes the event manager
     */
    public EventManager() {
        this.CSGOGUI = new CSGOGUI();
        this.DROPDOWNGUI = new DropdownGUI();
        Leapfrog.EVENT_BUS.register(this);
    }

    /**
     * Handles key press events
     * @param event Key press event
     */
    @Subscribe
    public void onKeyPress(KeyPressEvent event) {
        if (event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }

        if (mc.currentScreen != null) {
            return;
        }


        Leapfrog.MODULE.stream().forEach(module -> {
            if(event.getKey() == module.getKeybind().getValue().getBind()) {
                module.toggle();
            }
        });

        if (event.getKey() == Leapfrog.KEYBINDING.CSGOGUI_KEY.getDefaultKey().getCode()) {
            mc.setScreen(CSGOGUI);
        } else if (event.getKey() == Leapfrog.KEYBINDING.DROPDOWNGUI_KEY.getDefaultKey().getCode()) {
            mc.setScreen(DROPDOWNGUI);
        }
    }

    /**
     * Handles player tick events
     * @param event Player tick event
     */
    @Subscribe
    public void onPlayerTick(PlayerTickEvent event) {
        if (isNullCheck()) return;

        checkDeadPlayers();
    }

    /**
     * Checks for dead players and posts death events
     */
    private void checkDeadPlayers() {
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player.isDead() || player.getHealth() == 0) {
                Leapfrog.EVENT_BUS.post(new PlayerDeathEvent(player));
            }
        }
    }

    /**
     * Gets the CSGO GUI instance
     * @return CSGO GUI
     */
    public CSGOGUI getCSGOGUI() {
        return CSGOGUI;
    }

    /**
     * Gets the Dropdown GUI instance
     * @return Dropdown GUI
     */
    public DropdownGUI getDROPDOWNGUI() {
        return DROPDOWNGUI;
    }
}