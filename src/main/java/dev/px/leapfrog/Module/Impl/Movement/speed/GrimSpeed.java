package dev.px.leapfrog.Module.Impl.Movement.speed;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.Speed;
import dev.px.leapfrog.Module.Impl.Visual.FakePlayer;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.MathHelper;

public class GrimSpeed extends Mode<Speed> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public GrimSpeed(String name, Speed parent) {
        super(name, parent);
    }

    private ModeSetting tickMode = new ModeSetting("Tick Mode", this)
            .add(new SubMode("Pre"))
            .add(new SubMode("Post"))
            .setDefault("Pre");

    private BooleanSetting autoJump = new BooleanSetting("Auto jump", this, true);

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck()) return;
        switch (event.getStage()) {
            case Pre -> {
                if(tickMode.getValue().getName().equalsIgnoreCase("Pre")) {
                    handleStrafe();
                }
            }

            case Post -> {
                if(tickMode.getValue().getName().equalsIgnoreCase("Post")) {
                    handleStrafe();
                }
            }
        }
    }

    private void handleStrafe() {
        if(MovementUtil.isMoving() && mc.player.isOnGround() && autoJump.getValue()) {
            mc.player.jump();
        }

        int collisions = 0;
        Module fakeplayer = Leapfrog.MODULE.getModule(() -> FakePlayer.class);
        for (Entity entity : mc.world.getEntities()) {
            if (entity != null && entity != mc.player && entity instanceof LivingEntity && !(Leapfrog.MODULE.isModuleToggled(FakePlayer.class) && (((FakePlayer) fakeplayer).getFakePlayer() == entity)) && !(entity instanceof ArmorStandEntity) && MathHelper.sqrt((float) mc.player.squaredDistanceTo(entity)) <= 1.5) {
                collisions++;
            }
        }

        if (collisions > 0) {
            Vec2d vector2d = MovementUtil.handleStrafeMotion(0.08f * collisions);
            mc.player.setVelocity(mc.player.getVelocity().x + vector2d.x, mc.player.getVelocity().y, mc.player.getVelocity().z + vector2d.y);
        }
    }


}

