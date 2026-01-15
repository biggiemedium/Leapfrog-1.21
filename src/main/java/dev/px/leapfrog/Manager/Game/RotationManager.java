package dev.px.leapfrog.Manager.Game;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerJumpEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerUpdateVelocityEvent;
import dev.px.leapfrog.Event.Player.PlayerUpdateEvent;
import dev.px.leapfrog.Event.Render.Entity.RenderPlayerEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Exploit.RotationAdjustments;
import dev.px.leapfrog.Util.Game.Entity.PlayerUtil;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Interfaces.MixinHooks.IClientEntityPlayer;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Math.Rotations.Rotation;
import dev.px.leapfrog.Util.Network.PacketUtil;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

import static java.lang.Integer.MAX_VALUE;

/**
 * Manages player rotations for client-side and server-side synchronization.
 * This class handles rotation requests with different priorities and applies them
 * according to specified conditions.
 */
public class RotationManager implements Global {

    private final List<Rotation> requests = new ArrayList<>();
    // Relevant rotation values
    private float serverYaw, serverPitch, lastServerYaw, lastServerPitch, prevJumpYaw, prevYaw, prevPitch;
    private boolean rotate;

    // The current in use rotation
    private Rotation rotation;
    private int rotateTicks;


    public RotationManager() {

        Leapfrog.EVENT_BUS.register(this);
    }

    @Subscribe
    public void onPacketOutbound(PacketSendEvent event) {
        if (isNullCheck()) {
            return;
        }
        if (event.getPacket() instanceof PlayerMoveC2SPacket packet && packet.changesLook()) {
            float packetYaw = packet.getYaw(0.0f);
            float packetPitch = packet.getPitch(0.0f);
            serverYaw = packetYaw;
            serverPitch = packetPitch;
        }
    }

    /**
     * @see dev.px.leapfrog.mixin.Entity.MixinClientPlayerEntity#onTickHook(CallbackInfo)
     */
    public void onUpdate() {

        if (requests.isEmpty()) {
            rotation = null;
            return;
        }
        Rotation request = getRotationRequest();
        if (request == null) {
            if (isDoneRotating()) {
                rotation = null;
                return;
            }
        } else {
            rotation = request;
        }
        // fixes flags for aim % 360
        // GCD implementation maybe?
        if (rotation == null) {
            return;
        }
        rotateTicks = 0;
        rotate = true;
    }

    @Subscribe
    public void onMovementPackets(PlayerMotionEvent event) {
            if (rotation != null) {

                if (rotate) {
                    removeRotation(rotation);
                    event.cancel();
                    event.setYaw(rotation.getYaw());
                    event.setPitch(rotation.getPitch());
                    rotate = false;
                }

                if (rotation.isSnap()) {
                    rotation = null;
                }
            }
    }

//    @EventListener
//    public void onEntityRotationVector(final EntityRotationVectorEvent event) {
//        if (event.getEntity() instanceof ClientPlayerEntity && rotation != null) {
//            final float rotX = MathHelper.lerp(event.getTickDelta(), serverPitch, lastServerPitch);
//            final float rotY = MathHelper.lerp(event.getTickDelta(), serverYaw, lastServerYaw);
//            event.setPosition(RotationUtil.getRotationVector(rotX, rotY));
//        }
//    }

    @Subscribe
    public void onPlayerUpdate(PlayerUpdateEvent event) {
        if (event.getStage() == Event.Stage.Post) {
            lastServerYaw = ((IClientEntityPlayer) mc.player).getLastSpoofedYaw();
            lastServerPitch = ((IClientEntityPlayer) mc.player).getLastSpoofedPitch();
        }
    }

    @Subscribe
    public void onKeyboardTick(InputMoveEvent event) {
        if(isNullCheck()) return;
        if(!Leapfrog.MODULE.isModuleToggled(RotationAdjustments.class)) {
            return;
        }
        if(!((RotationAdjustments) Leapfrog.MODULE.getModule(RotationAdjustments.class)).getGrimFixState()) {
            return;
        }

        if (rotation != null && mc.player != null) {
            float forward = mc.player.input.movementForward;
            float sideways = mc.player.input.movementSideways;
            float delta = (mc.player.getYaw() - rotation.getYaw()) * MathHelper.RADIANS_PER_DEGREE;
            float cos = MathHelper.cos(delta);
            float sin = MathHelper.sin(delta);
            mc.player.input.movementSideways = Math.round(sideways * cos - forward * sin);
            mc.player.input.movementForward = Math.round(forward * cos + sideways * sin);
        }
    }

    @Subscribe
    public void onUpdateVelocity(PlayerUpdateVelocityEvent event) {
        if(!Leapfrog.MODULE.isModuleToggled(RotationAdjustments.class)) {
            return;
        }
        if(!((RotationAdjustments) Leapfrog.MODULE.getModule(RotationAdjustments.class)).getGrimFixState()) {
            return;
        }
        if (rotation != null) {
            event.cancel();
            event.setMovementInput(movementInputToVelocity(rotation.getYaw(), event.getMovementInput(), event.getSpeed()));
        }
    }

    @Subscribe
    public void onPlayerJump(PlayerJumpEvent event) {
        if(!Leapfrog.MODULE.isModuleToggled(RotationAdjustments.class)) {
            return;
        }
        if(!((RotationAdjustments) Leapfrog.MODULE.getModule(RotationAdjustments.class)).getGrimFixState()) {
            return;
        }
        if (rotation != null) {
            if (event.getStage() == Event.Stage.Pre) {
                prevJumpYaw = mc.player.getYaw();
                mc.player.setYaw(rotation.getYaw());
            } else {
                mc.player.setYaw(prevJumpYaw);
            }
        }

    }

    @Subscribe
    public void onRenderPlayer(RenderPlayerEvent event) {
        if (event.getPlayer() == mc.player && rotation != null) {
            // Match packet server rotations
            event.setYaw(MathUtil.interpolateFloat(prevYaw, getServerYaw(), mc.getRenderTickCounter().getTickDelta(false)));
            event.setPitch(MathUtil.interpolateFloat(prevPitch, getServerPitch(), mc.getRenderTickCounter().getTickDelta(false)));
            prevYaw = event.getYaw();
            prevPitch = event.getPitch();
            event.cancel();
        }
    }

    /**
     * @param rotation
     */
    public void setRotation(Rotation rotation) {

        if (rotation.getPriority() == MAX_VALUE) {
            this.rotation = rotation;
        }

        Rotation request = requests.stream().filter(r -> rotation.getPriority() == r.getPriority()).findFirst().orElse(null);
        if (request == null) {
            requests.add(rotation);
        } else {
            // r.setPriority();
            request.setYaw(rotation.getYaw());
            request.setPitch(rotation.getPitch());
        }
    }

    /**
     * @param yaw
     * @param pitch
     */
    public void setRotationClient(float yaw, float pitch) {
        if (mc.player == null) {
            return;
        }
        mc.player.setYaw(yaw);
        mc.player.setPitch(MathHelper.clamp(pitch, -90.0f, 90.0f));
    }


    public void setRotationSilent(final float yaw, final float pitch, final boolean grim) {
        if(isNullCheck()) return;
        if (grim) {
            setRotation(new Rotation(MAX_VALUE, yaw, pitch, true));
            PacketUtil.sendPacket(new PlayerMoveC2SPacket.Full(
                    mc.player.getX(), mc.player.getY(), mc.player.getZ(), yaw, pitch, mc.player.isOnGround()));
        } else {
            PacketUtil.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(yaw, pitch, mc.player.isOnGround()));
        }
    }

    public void setRotationSilentSync(boolean grim) {
        float yaw = mc.player.getYaw();
        float pitch = mc.player.getPitch();
        if (grim) {
            setRotation(new Rotation(MAX_VALUE, yaw, pitch, true));
            PacketUtil.sendPacket(new PlayerMoveC2SPacket.Full(
                    mc.player.getX(), mc.player.getY(), mc.player.getZ(), yaw, pitch, mc.player.isOnGround()));
            // Managers.NETWORK.sendSequencedPacket((s) -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, s));
        } else {
            PacketUtil.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(yaw, pitch, mc.player.isOnGround()));
        }
    }

    public void setRotationSilentSync() {
        float yaw = mc.player.getYaw();
        float pitch = mc.player.getPitch();
        setRotation(new Rotation(MAX_VALUE, yaw, pitch, true));
        PacketUtil.sendPacket(new PlayerMoveC2SPacket.Full(
                mc.player.getX(), mc.player.getY(), mc.player.getZ(), yaw, pitch, mc.player.isOnGround()));
        // Managers.NETWORK.sendSequencedPacket((s) -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, s));
    }

    /**
     * @param request
     */
    public boolean removeRotation(Rotation request) {
        return requests.remove(request);
    }

    public boolean isRotationBlocked(int priority) {
        return rotation != null && priority < rotation.getPriority();
    }

    /**
     * @return
     */
    public boolean isDoneRotating() {
        return rotateTicks > ((RotationAdjustments) Leapfrog.MODULE.getModule(RotationAdjustments.class)).preserveTicks.getValue().floatValue();
    }

    public boolean isRotating() {
        return rotation != null;
    }

    public float getRotationYaw() {
        return rotation.getYaw();
    }

    public float getRotationPitch() {
        return rotation.getPitch();
    }

    /**
     * @return
     */
    public float getServerYaw() {
        return serverYaw;
    }

    /**
     * @return
     */
    public float getWrappedYaw() {
        return MathHelper.wrapDegrees(serverYaw);
    }

    /**
     * @return
     */
    public float getServerPitch() {
        return serverPitch;
    }

    //
    private Vec3d movementInputToVelocity(float yaw, Vec3d movementInput, float speed) {
        double d = movementInput.lengthSquared();
        if (d < 1.0E-7) {
            return Vec3d.ZERO;
        }
        Vec3d vec3d = (d > 1.0 ? movementInput.normalize() : movementInput).multiply(speed);
        float f = MathHelper.sin(yaw * MathHelper.RADIANS_PER_DEGREE);
        float g = MathHelper.cos(yaw * MathHelper.RADIANS_PER_DEGREE);
        return new Vec3d(vec3d.x * (double) g - vec3d.z * (double) f, vec3d.y, vec3d.z * (double) g + vec3d.x * (double) f);
    }

    private Rotation getRotationRequest() {
        Rotation rotationRequest = null;
        int priority = 0;
        for (Rotation request : requests) {
            if (request.getPriority() > priority) {
                rotationRequest = request;
                priority = request.getPriority();
            }
        }
        return rotationRequest;
    }
}



