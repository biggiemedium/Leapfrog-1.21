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
import dev.px.leapfrog.Setting.SettingGroup;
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

    // ========== General/Default Settings ==========
    private final BooleanSetting settingA;
    private final BooleanSetting settingB;
    private final BooleanSetting settingC;

    // ========== Group D Settings ==========
    private final BooleanSetting settingD;
    private final SettingGroup groupD;
    private final BooleanSetting settingE;
    private final BooleanSetting settingF;

    // ========== Group Attack Settings ==========
    private final SettingGroup attackGroup;
    private final BooleanSetting autoAttack;
    private final NumberSetting attackDelay;

    public TestModule() {
        super();

        // ========== General Settings (always visible) ==========
        settingA = new BooleanSetting("Setting A", this, true);
        settingB = new BooleanSetting("Setting B", this, false,
                () -> ! settingA.getValue()); // Hide if SettingA = false
        settingC = new BooleanSetting("Setting C", this, false,
                () -> !settingA.getValue()); // Hide if SettingA = false

        // ========== Conditional Group D ==========
        // Setting D acts as a toggle for the group
        settingD = new BooleanSetting("Enable Group D", this, false,
                () -> !settingC.getValue()); // Hide if SettingC = false

        // Create group that shows when settingD is true
        groupD = new SettingGroup("Group D Settings", this,
                () -> !settingD.getValue()); // Hide group if settingD = false

        // Settings inside Group D
        settingE = new BooleanSetting("Setting E", groupD, true);
        settingF = new BooleanSetting("Setting F", groupD, false,
                () -> !settingE.getValue()); // Hide if SettingE = false

        // ========== Always Visible Group ==========
        attackGroup = new SettingGroup("Attack Settings", this);

        autoAttack = new BooleanSetting("Auto Attack", attackGroup, true);
        attackDelay = new NumberSetting("Attack Delay", attackGroup, 500, 0, 2000, 50,
                () -> !autoAttack.getValue()); // Hide if autoAttack = false
    }

    @Override
    protected void onEnable() {
        super.onEnable();
        // Initialize the queue with the latest size value
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck()) return;

    }

}