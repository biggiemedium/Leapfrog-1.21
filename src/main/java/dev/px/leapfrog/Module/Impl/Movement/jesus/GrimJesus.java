package dev.px.leapfrog.Module.Impl.Movement.jesus;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Event.World.WorldBlockAABBEvent;
import dev.px.leapfrog.Module.Impl.Movement.Jesus;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Entity.PlayerUtil;
import dev.px.leapfrog.mixin.Accessor.IMixinPlayerMoveC2SPacket;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class GrimJesus extends Mode<Jesus> {

    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public GrimJesus(String name, Jesus parent) {
        super(name, parent);
    }
    private final NumberSetting bobForce = new NumberSetting("Bob Force", this, 0.005, 0, 1, 3);
    private final BooleanSetting changeSpeed = new BooleanSetting("Change Speed", this, true);
    private final NumberSetting waterSpeed = new NumberSetting("Water Speed", this, 1.175, 0, 2, 3);

    /**
     * State tracking variables
     */
    private boolean move = false;
    private boolean inWater = false;
    private boolean isSlowed = false;

    @Override
    public void onEnable() {
        inWater = false;
        isSlowed = false;
    }

    @Subscribe
    public void onPlayerMotion(PlayerMotionEvent event) {
        if (isNullCheck()) return;

        ClientPlayerEntity player = mc.player;

        // Check if player is in water
        if (mc.world.getBlockState(player.getBlockPos().down()).getBlock() == Blocks.WATER ||
                mc.world.getBlockState(player.getBlockPos()).getBlock() == Blocks.WATER) {
            if (!inWater) {
                isSlowed = false;
            }
            inWater = true;
        } else {
            inWater = false;
        }

        // Handle movement on liquid surface
        if (event.getStage() == PlayerMotionEvent.Stage.Pre) {
            if ((player.isTouchingWater() && !player.isSubmergedInWater()) ||
                    (player.isInLava() && !player.isSubmergedIn(FluidTags.LAVA))) {

                // Apply bouncing effect to stay on surface
                player.setVelocity(
                        player.getVelocity().x,
                        bobForce.getValue().doubleValue(),
                        player.getVelocity().z
                );

                // Apply custom water speed movement if enabled
                if (changeSpeed.getValue() &&
                        !(player.isInLava() && !player.isSubmergedIn(FluidTags.LAVA)) &&
                        !isSlowed) {

                    double motion = waterSpeed.getValue().doubleValue();

                    // Apply speed/slowness effects to movement speed
                    if (player.hasStatusEffect(StatusEffects.SPEED)) {
                        motion *= 1.2 + player.getStatusEffect(StatusEffects.SPEED).getAmplifier() * 0.2;
                    }

                    if (player.hasStatusEffect(StatusEffects.SLOWNESS)) {
                        motion /= 1.2 + player.getStatusEffect(StatusEffects.SLOWNESS).getAmplifier() * 0.2;
                    }

                    // Calculate movement direction from input
                    double forward = player.input.movementForward;
                    double sideways = player.input.movementSideways;
                    double yaw = getYaw(forward, sideways);

                    // Calculate X and Z movement based on yaw
                    double x = Math.cos(Math.toRadians(yaw + 90.0f));
                    double z = Math.sin(Math.toRadians(yaw + 90.0f));

                    // Set velocity based on calculated direction
                    if (move) {
                        Vec3d currentVel = player.getVelocity();
                        player.setVelocity(motion * x, currentVel.y, motion * z);

                        event.setX(motion * x);
                        event.setZ(motion * z);
                    } else {
                        Vec3d currentVel = player.getVelocity();
                        player.setVelocity(0, currentVel.y, 0);

                        event.setX(0);
                        event.setZ(0);
                    }
                }
            }
        }
    }

    @Subscribe
    public void onCollision(WorldBlockAABBEvent event) {
        if (isNullCheck()) return;

        if (event.getState().getBlock() instanceof FluidBlock) {
            ClientPlayerEntity player = mc.player;

            if (player == null) return;

            double playerY = player.getY();
            double blockY = event.getPos().getY();

            if ((player.isTouchingWater() && !player.isSubmergedInWater()) ||
                    (player.isInLava() && !player.isSubmergedIn(FluidTags.LAVA))) {

                if (playerY >= blockY) {
                    event.cancel();
                    event.setState(Blocks.STONE.getDefaultState());
                }
            }
        }
    }

    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if (isNullCheck()) return;

        if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            isSlowed = true;
        }
    }

    /**
     * Calculate yaw based on movement input
     */
    private double getYaw(double forward, double sideways) {
        double yaw = mc.player.getYaw();

        if (forward > 0) {
            move = true;
            yaw += sideways > 0 ? -45 : sideways < 0 ? 45 : 0;
        } else if (forward < 0) {
            move = true;
            yaw += sideways > 0 ? -135 : sideways < 0 ? 135 : 180;
        } else {
            move = sideways != 0;
            yaw += sideways > 0 ? -90 : sideways < 0 ? 90 : 0;
        }

        return yaw;
    }
}
