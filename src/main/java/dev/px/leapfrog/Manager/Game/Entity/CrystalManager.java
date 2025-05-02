package dev.px.leapfrog.Manager.Game.Entity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerUpdateEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Util.ADT.EntityTracker.EntityTracker;
import dev.px.leapfrog.Util.Global;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Manager for tracking end crystals and their relationships to players.
 * Used for crystal PvP mechanics and related functionality.
 *
 * @author PX
 * @since 2025-04-14
 */
public class CrystalManager extends EntityTracker<EndCrystalEntity> implements Global {

    @Override
    public void update() {

    }

    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {

    }

}
