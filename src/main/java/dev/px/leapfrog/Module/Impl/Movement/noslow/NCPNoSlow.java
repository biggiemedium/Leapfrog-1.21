package dev.px.leapfrog.Module.Impl.Movement.noslow;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.NoSlow.PlayerSlowDownEvent;
import dev.px.leapfrog.Module.Impl.Movement.NoSlow;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class NCPNoSlow extends Mode<NoSlow> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public NCPNoSlow(String name, NoSlow parent) {
        super(name, parent);
    }

    @Subscribe
    public void onMotionUpdate(PlayerMotionEvent event) {
        if (isNullCheck()) return;
        switch (event.getStage()) {
            case Pre -> {
                if (mc.player.isBlocking()) {
                    getParent().sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
                }
            }
            case Post -> {
                if (mc.player.isBlocking()) {
                    Hand activeHand = mc.player.getActiveHand();
                    BlockHitResult hitResult = new BlockHitResult(
                            new Vec3d(0, 0, 0),
                            Direction.DOWN,
                            BlockPos.ORIGIN,
                            false
                    );
                    getParent().sendPacket(new PlayerInteractBlockC2SPacket(activeHand, hitResult, 0));
                }
            }

        }
    }

    @Subscribe
    public void onSlowDown(PlayerSlowDownEvent event) {
        event.setMultiplier(1.0f, 1.0f);
        event.cancel();
    }
}
