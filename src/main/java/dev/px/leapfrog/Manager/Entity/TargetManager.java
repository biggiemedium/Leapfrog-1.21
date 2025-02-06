package dev.px.leapfrog.Manager.Entity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Entity.PlayerUtil;
import dev.px.leapfrog.Util.Global;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * @author Alan
 * @since 3/03/2022
 */
public class TargetManager extends ConcurrentLinkedQueue<LivingEntity> implements Global {

    boolean players = true;
    boolean invisibles = false;
    boolean animals = false;
    boolean mobs = false;
    boolean teams = false;
    private int loadedEntitySize;

    private LivingEntity currentTarget;

    public TargetManager() {
        Leapfrog.EVENT_BUS.register(this);
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(mc.player == null || mc.world == null) return;
        if(mc.player.age % 150 == 0 || loadedEntitySize != mc.world.getEntities().spliterator().getExactSizeIfKnown()) {
            this.updateTargets();
            loadedEntitySize = (int) mc.world.getEntities().spliterator().getExactSizeIfKnown();
        }
    }

    public void updateTargets() {
        try {
            ArrayList<LivingEntity> targets = new ArrayList<>();

            Iterator<Entity> entityIterator = mc.world.getEntities().iterator();
            while (entityIterator.hasNext()) {
                Entity entity = entityIterator.next();
                if (entity instanceof LivingEntity livingEntity) {
                    targets.add(livingEntity);
                }
            }


            this.clear();
            this.addAll(targets);

        } catch (Exception ignored) {

            ignored.printStackTrace();
        }
    }

    private LivingEntity getCurrentTarget() {
        if(isNullCheck()) {
            this.currentTarget = null;
        }

        return currentTarget;
    }

}
