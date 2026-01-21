package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Entity.BoatMoveEvent;
import dev.px.leapfrog.Event.Entity.BoatPaddleEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.SubType;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Release.Beta;
import net.minecraft.network.packet.s2c.play.VehicleMoveS2CPacket;
import net.minecraft.util.math.Vec3d;

@Module.ModuleInterface(name = "Boat Fly", type = Type.Movement, subType = SubType.FLIGHT, description = "Lets you fly in boats")
public class BoatFly extends Module {

    private NumberSetting speed = new NumberSetting("Speed", this, 10, 0, 50, 1);
    private NumberSetting verticalSpeed = new NumberSetting("Vertical Speed", this, 6, 0, 20, 1);
    private NumberSetting fallSpeed = new NumberSetting("Fall Speed", this, 0.1, 0, 1, 2);
    private BooleanSetting cancelServerPackets = new BooleanSetting("Cancel Server Packets", this, false);

    public BoatFly() {
    }

    /**
     * Velocity calculation: V = (horizontal_input * speed/20, vertical_control, horizontal_input * speed/20)
     *
     * Gravity override: 0.0 prevents vel.y -= 0.04 per tick
     * Decay override: 0.98 applies 2% velocity reduction per tick to X/Z only
     */
    @Subscribe
    public void onBoatMove(BoatMoveEvent event) {
        if(isNullCheck()) return;
        if (event.getBoat().getControllingPassenger() != mc.player) return;

        event.cancel();

        // Set custom physics parameters
        event.setGravity(0.0); // No gravity for hovering
        event.setVelocityDecay(0.98f); // Custom air resistance

        event.getBoat().setYaw(mc.player.getYaw());

        // Horizontal movement
        Vec3d vel = getHorizontalVelocity(speed.getValue().doubleValue());
        double velX = vel.getX();
        double velY = 0;
        double velZ = vel.getZ();

        /**
         * Vertical velocity mapping:
         * Jump: +verticalSpeed/20 blocks/tick
         * Sneak: -verticalSpeed/20 blocks/tick
         * Idle + fallSpeed > 0: -fallSpeed/20 blocks/tick
         * Idle + fallSpeed = 0: 0 blocks/tick (perfect hover)
         */
        if (mc.options.jumpKey.isPressed()) {
            velY = verticalSpeed.getValue().doubleValue() / 20;
        } else if (mc.options.sprintKey.isPressed()) {
            velY = -verticalSpeed.getValue().doubleValue() / 20;
        } else if (fallSpeed.getValue().doubleValue() > 0) {
            velY = -fallSpeed.getValue().doubleValue() / 20;
        }

        event.setVelocity(velX, velY, velZ);
    }

    @Subscribe
    public void onBoatPaddle(BoatPaddleEvent event) {
        if (event.getBoat().getControllingPassenger() != mc.player) return;

        event.setPressing(false);
    }

    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacket() instanceof VehicleMoveS2CPacket && cancelServerPackets.getValue()) {
            event.cancel();
        }
    }

    /**
     * Horizontal velocity calculation with diagonal normalization:
     *
     * Base: V = direction_vector * (bps / 20)
     * Diagonal: V *= (1 / √2) ≈ 0.707 to prevent √2 speed advantage
     *
     * Forward/Back: Vec3d.fromPolar(0, yaw) = (sin(-yaw), 0, cos(-yaw))
     * Left/Right: Vec3d.fromPolar(0, yaw + 90) = (sin(-yaw-90), 0, cos(-yaw-90))
     *
     * @author Meteor Client
     */
    private Vec3d getHorizontalVelocity(double bps) {
        float yaw = mc.player.getYaw();

        Vec3d forward = Vec3d.fromPolar(0, yaw); // (sin(-yaw), 0, cos(-yaw))
        Vec3d right = Vec3d.fromPolar(0, yaw + 90); // (cos(yaw), 0, -sin(yaw))
        double velX = 0;
        double velZ = 0;

        boolean movingForwardBack = false;
        if (mc.player.input.pressingForward) {
            velX += forward.x / 20 * bps;
            velZ += forward.z / 20 * bps;
            movingForwardBack = true;
        }
        if (mc.player.input.pressingBack) {
            velX -= forward.x / 20 * bps;
            velZ -= forward.z / 20 * bps;
            movingForwardBack = true;
        }

        boolean movingLeftRight = false;
        if (mc.player.input.pressingRight) {
            velX += right.x / 20 * bps;
            velZ += right.z / 20 * bps;
            movingLeftRight = true;
        }
        if (mc.player.input.pressingLeft) {
            velX -= right.x / 20 * bps;
            velZ -= right.z / 20 * bps;
            movingLeftRight = true;
        }

        /**
         * Diagonal normalization: |V_diagonal| = |V_cardinal|
         * Without: |V_diagonal| = √2 * |V_cardinal| ≈ 1.414x speed
         * With: |V_diagonal| *= (1/√2) ≈ 0.707 normalization factor
         */
        if (movingForwardBack && movingLeftRight) {
            double diagonalFactor = 1.0 / Math.sqrt(2); // ≈ 0.7071067811865476
            velX *= diagonalFactor;
            velZ *= diagonalFactor;
        }

        return new Vec3d(velX, 0, velZ);
    }
}
