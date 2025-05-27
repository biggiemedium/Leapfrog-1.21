package dev.px.leapfrog.Event.World;

import dev.px.leapfrog.Event.Event;
import net.minecraft.entity.projectile.FireworkRocketEntity;

public class WorldRemoveFireworkEvent extends Event {

    private FireworkRocketEntity rocket;

    public WorldRemoveFireworkEvent(FireworkRocketEntity rocket) {
        this.rocket = rocket;
    }

    public FireworkRocketEntity getRocket() {
        return rocket;
    }

    public void setRocket(FireworkRocketEntity rocket) {
        this.rocket = rocket;
    }
}
