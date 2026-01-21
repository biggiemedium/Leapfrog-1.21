package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.SubType;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Util.Game.Entity.CrystalUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;

@Module.ModuleInterface(name = "Auto Log", type = Type.Combat, subType = SubType.DEFENSE, description = "Logs out when your about to die")
public class AutoLog extends Module {

    public AutoLog() {

    }

    @Subscribe
    public void onMotionUpdate(PlayerMotionEvent event) {
        if(isNullCheck()) return;

        // crystals are going to be harder to calculate do this first
        for(Entity e : mc.world.getEntities()) {
            if(e == null) continue;
            if(!(e instanceof EndCrystalEntity)) continue;

            // thread moving in sync with game thread -> we need to calculate this check as fast as possible
            // We could perhaps multi-thread if needed
            Leapfrog.THREAD.task().onGameThread().execute(() -> {

            });
        }

        // then we need to check for other damage sources that could kill us like swords, TNT, mobs, etc
    }

    private boolean isCrystalLethal() {

        return false;
    }


}
