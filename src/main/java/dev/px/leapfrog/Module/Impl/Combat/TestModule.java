package dev.px.leapfrog.Module.Impl.Combat;


import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.World.WorldBlockAABBEvent;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.ADT.Bind;
import dev.px.leapfrog.Util.Interfaces.IMixinPlayerInteractEntityC2SPacket;
import dev.px.leapfrog.Util.Math.MovementUtil;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Math.timer.Timer;
import dev.px.leapfrog.Util.Release.Development;

import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;


import java.awt.*;
import java.util.HashMap;

@Development
@Module.ModuleInterface(name = "Test Module", type = Type.Combat, description = "Test Module", keyBind = 71)
public class TestModule extends Module {

    private final NumberSetting extendDuration = new NumberSetting("Extend Duration", this, 10, 1, 60, 1);


    private boolean phasing;

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {



        if (event.getStage() == Event.Stage.Pre) {
            this.phasing = false;

            final double rotation = Math.toRadians(mc.player.getYaw());

            final double x = Math.sin(rotation);
            final double z = Math.cos(rotation);

            if (mc.player.horizontalCollision) {
                mc.player.setPosition(mc.player.getX() - x * 0.005, mc.player.getY(), mc.player.getZ() + z * 0.005);
                this.phasing = true;
            } else if (this.insideBlock()) {
                this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(mc.player.getX() - x * 1.5, mc.player.getY(), mc.player.getZ() + z * 1.5, false));

                mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x * 0.3D, mc.player.getVelocity().y, mc.player.getVelocity().z* 0.3D));

                this.phasing = true;
            }
        }
    }

    @Subscribe
    public void block(WorldBlockAABBEvent event) {
        if (event.getState().getBlock() instanceof AirBlock && phasing) {
            final double x = event.getPos().getX(), y = event.getPos().getY(), z = event.getPos().getZ();

            if (y < mc.player.getY()) {
                event.cancel();

              //  event.setBoundingBox(AxisAlignedBB.fromBounds(-15, -1, -15, 15, 1, 15).offset(x, y, z));
            }
        }
    }

    /**
     * Checks if the player is inside a block
     *
     * @return inside block
     */
    public boolean insideBlock() {
        if (mc.player.age < 5) {
            return false;
        }

        final ClientPlayerEntity player = mc.player;
        final ClientWorld world = mc.world;
        final Box bb = player.getBoundingBox();
        for (int x = MathHelper.floor(bb.minX); x < MathHelper.floor(bb.maxX) + 1; ++x) {
            for (int y = MathHelper.floor(bb.minY); y < MathHelper.floor(bb.maxY) + 1; ++y) {
                for (int z = MathHelper.floor(bb.minZ); z < MathHelper.floor(bb.maxZ) + 1; ++z) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = world.getBlockState(pos);

                    if (!state.isAir()) {
                        VoxelShape shape = state.getCollisionShape(world, pos);
                        for (Box box : shape.getBoundingBoxes()) {
                            if (box.offset(pos).intersects(bb)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
}