package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Util.Entity.PlayerUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

@Module.ModuleInterface(name = "Trigger Bot", type = Type.Combat)
public class TriggerBot extends Module {

    public TriggerBot() {

    }

    private PlayerEntity target = null;

    @Subscribe
    public void onTick(PlayerTickEvent event) {

    }

}
