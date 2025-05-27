package dev.px.leapfrog.Module.Impl.Movement.speed;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMoveEvent;
import dev.px.leapfrog.Module.Impl.Movement.Speed;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.block.Blocks;

public class NCPSpeed extends Mode<Speed> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public NCPSpeed(String name, Speed parent) {
        super(name, parent);
    }

    private BooleanSetting strict = new BooleanSetting("Strict", this, false);
    
    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Subscribe
    public void onStrafe(PlayerMoveEvent event) {

        if (mc.player.fallDistance >= 5.0f || mc.player.isSneaking() || mc.player.isClimbing() || mc.world.getBlockState(mc.player.getBlockPos()).getBlock() == Blocks.COBWEB || mc.player.getAbilities().flying)
            return;

    }

}
