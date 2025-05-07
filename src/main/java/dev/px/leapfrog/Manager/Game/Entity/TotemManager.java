package dev.px.leapfrog.Manager.Game.Entity;

import com.google.common.eventbus.Subscribe;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashMap;

public class TotemManager extends HashMap<PlayerEntity, Integer> {


    @Subscribe
    public void onDisconnect() {
        this.clear();
    }

}
