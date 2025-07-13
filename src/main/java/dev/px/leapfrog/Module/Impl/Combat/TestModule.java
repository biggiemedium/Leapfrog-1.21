package dev.px.leapfrog.Module.Impl.Combat;


import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Event.World.WorldBlockAABBEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.ADT.Bind;
import dev.px.leapfrog.Util.ADT.CircularQueue;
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
import java.util.List;
import java.util.Queue;

@Development
@Module.ModuleInterface(name = "Test Module", type = Type.Combat, description = "Test Module", keyBind = 71)
public class TestModule extends Module {

    private final NumberSetting extendDuration = new NumberSetting("Extend Duration", this, 10, 1, 60, 1);

    private final NumberSetting fadeTime = new NumberSetting("Fade (Sec)", this, 1.5, 0.5, 5, 2);
    private final BooleanSetting stayTrail = new BooleanSetting("Persistent While Still", this, true);
    private final BooleanSetting groundTraceWhileJumping = new BooleanSetting("Render Jump Ground", this, true);

    private Queue<BlockPos> visitedPositions;

    @Override
    protected void onEnable() {
        super.onEnable();
        // Initialize the queue with the latest size value
        visitedPositions = new CircularQueue<>(extendDuration.getValue().intValue());
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck()) return;

        BlockPos currentPos = mc.player.getBlockPos().down();

        if (!(mc.world.getBlockState(currentPos).getBlock() instanceof AirBlock)) {
            if (visitedPositions.isEmpty() || !visitedPositions.peek().equals(currentPos)) {
                visitedPositions.add(currentPos);
                Leapfrog.RENDERER.addPlacement(currentPos, (int) (fadeTime.getValue().intValue() * 1000));
            }
        }

    }

}