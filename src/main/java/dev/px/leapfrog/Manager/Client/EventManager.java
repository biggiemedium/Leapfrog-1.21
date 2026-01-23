package dev.px.leapfrog.Manager.Client;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Entity.EntityDeathEvent;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Game.KeyPressEvent;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Network.PlayerConnectEvent;
import dev.px.leapfrog.Event.Network.PlayerDisconnectEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.GUI.CSGOGUI.CSGOGUI;
import dev.px.leapfrog.UI.GUI.DropdownGUI.DropdownGUI;
import dev.px.leapfrog.UI.GUI.TreeGUI.TreeGUI;
import dev.px.leapfrog.Util.Global;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRemoveS2CPacket;
import org.lwjgl.glfw.GLFW;

import java.util.*;


/**
 * Manages client events and GUI interactions
 */
public class EventManager implements Global {

    public final CSGOGUI CSGOGUI;
    public final DropdownGUI DROPDOWNGUI;
    public final TreeGUI TREEGUI;
    private final Map<UUID, String> playerNameCache = new HashMap<>();

    public EventManager() {
        this.CSGOGUI = new CSGOGUI();
        this.DROPDOWNGUI = new DropdownGUI();
        this.TREEGUI = new TreeGUI();
        Leapfrog.EVENT_BUS.register(this);
    }

    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if(isNullCheck()) return;
        if(event.getPacket() instanceof PlayerListS2CPacket packet) {
            if (packet.getActions().contains(PlayerListS2CPacket.Action.ADD_PLAYER)) {
                for(PlayerListS2CPacket.Entry entry : packet.getPlayerAdditionEntries()) {
                    UUID uuid = entry.profile().getId();
                    String name = entry.profile().getName();

                    playerNameCache.put(uuid, name);

                    Leapfrog.EVENT_BUS.post(new PlayerConnectEvent(uuid, name));
                }
            }
        } else if(event.getPacket() instanceof PlayerRemoveS2CPacket packet) {
            for(UUID id :  packet.profileIds()) {
                // Get the cached name -> fallback to "Unknown Player" if not found
                String playerName = playerNameCache.getOrDefault(id, "Unknown Player");
                Leapfrog.EVENT_BUS.post(new PlayerDisconnectEvent(id, playerName));

                // Remove from cache
                playerNameCache.remove(id);
            }
        }
    }

    @Subscribe
    public void onServerDisconnect(DisconnectEvent event) {
        playerNameCache.clear();
    }

    /**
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

        if(event.getKey() ==  KeyBindingHelper.getBoundKeyOf(Leapfrog.KEYBINDING.CSGOGUI_KEY).getCode()) {
            mc.setScreen(CSGOGUI);
        } else if(event.getKey() ==  KeyBindingHelper.getBoundKeyOf(Leapfrog.KEYBINDING.DROPDOWNGUI_KEY).getCode()) {
            mc.setScreen(DROPDOWNGUI);
        } else if(event.getKey() ==  KeyBindingHelper.getBoundKeyOf(Leapfrog.KEYBINDING.TREEGUI_KEY).getCode()) {
            mc.setScreen(TREEGUI);
        }

    }

    /**
     * @param event Player tick event
     */
    @Subscribe
    public void onPlayerTick(PlayerTickEvent event) {
        if (isNullCheck()) return;

        if(event.getStage() == Event.Stage.Post) {
            mc.world.getEntities().forEach(entity -> {
                if (entity instanceof LivingEntity e && e.isDead()) {
                    EntityDeathEvent entityDeathEvent = new EntityDeathEvent(e);
                    Leapfrog.EVENT_BUS.post(entityDeathEvent);
                }
            });
        }
    }
}