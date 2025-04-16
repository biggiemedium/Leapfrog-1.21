package dev.px.leapfrog.Util.Interfaces;

import net.minecraft.entity.Entity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;

public interface IMixinPlayerInteractEntityC2SPacket {

    /**
     * @return
     */
    Entity getEntity();

    /**
     * @return
     */
    PlayerInteractEntityC2SPacket.InteractType getType();

}
