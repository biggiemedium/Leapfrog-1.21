package dev.px.leapfrog.Util;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Visuals.NanoVGManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.slf4j.Logger;

public interface Global {

    MinecraftClient mc = MinecraftClient.getInstance();

    ClientPlayerEntity playerSP = mc.player;

    Logger LOGGER = Leapfrog.LOGGER;

    default NanoVGManager getNanoVGManager() {
        return Leapfrog.NANOVG;
    }

    default boolean isNullCheck() {
        return mc.player == null || mc.world == null;
    }
}
