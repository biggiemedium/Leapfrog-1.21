package dev.px.leapfrog.Module.Impl.Movement.wallclimb;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.WallClimb;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;
import dev.px.leapfrog.Util.Render.ChatUtil;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.stream.IntStream;

public class WatchdogWallClimb extends Mode<WallClimb> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public WatchdogWallClimb(String name, WallClimb parent) {
        super(name, parent);
    }

    private boolean active;

    @Override
    public void onEnable() {
        ChatUtil.info("Must be holding a block for Wallclimb to work");
    }

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if(isNullCheck()) return;

        if(event.getStage() == Event.Stage.Pre) {
            if(mc.player.horizontalCollision) {
                if (mc.player.isOnGround()) {
                    active = true;
                }

                if (active) {
                    int block = this.getItemInHotbar();

                    if (block != -1) {
                        Leapfrog.INVENTORY.setSlot(block);
                        if (Leapfrog.INVENTORY.getServerSlot() == block) {
                            BlockHitResult hitResult = new BlockHitResult(
                                    new Vec3d(0, 1, 0),
                                    Direction.UP,
                                    BlockPos.ORIGIN,
                                    false
                            );
                            getParent().sendSequencedPacket(id -> new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hitResult, id));
                        }

                        MovementUtil.setMotionXYZ(mc.player.getVelocity().x, 0.42f, mc.player.getVelocity().z);
                    }
                }
            } else {
                active = false;
            }
        }
    }

    private int getItemInHotbar() {
        return IntStream.range(0, 9)
                .filter(i -> mc.player.getInventory().getStack(i).getItem() instanceof BlockItem)
                .findFirst()
                .orElse(-1);
    }
}
