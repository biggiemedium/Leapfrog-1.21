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


    @Subscribe
    public void onMotion(PlayerMotionEvent event) {

        if (event.getStage() == Event.Stage.Pre) {

        }
    }


}