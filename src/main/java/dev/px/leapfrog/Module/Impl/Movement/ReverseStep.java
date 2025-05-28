package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.NumberSetting;

@Module.ModuleInterface(name = "Reverse Step", type = Type.Movement, description = "Makes you fall faster")
public class ReverseStep extends Module {

    public ReverseStep() {

    }

    private NumberSetting fallDistance = new NumberSetting("Fall distance", this, 3, 0, 10, 1);

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if(isNullCheck()) return;
        if(Leapfrog.ANTICHEAT.hasPassed(300)) return;
        if (mc.player.isRiding() || mc.player.isFallFlying() || mc.player.isHoldingOntoLadder() || mc.player.isInLava() || mc.player.isTouchingWater() || mc.player.input.jumping || mc.player.input.sneaking) {
            return;
        }

        if (mc.player.isOnGround() && nearBlock(fallDistance.getValue().doubleValue())) {
            mc.player.setVelocity(mc.player.getVelocity().getX(), -fallDistance.getValue().doubleValue(), mc.player.getVelocity().getZ());
        }
    }

    private boolean nearBlock(double height) {
        for (double i = 0; i < height + 0.5; i += 0.01) {
            if (!mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(0, -i, 0))) return true;
        }

        return false;
    }

    @Override
    public String getMetaData() {
        return String.valueOf(fallDistance.getValue().floatValue());
    }
}
