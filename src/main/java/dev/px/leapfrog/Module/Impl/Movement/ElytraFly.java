package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerTravelEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Release.Beta;
import dev.px.leapfrog.mixin.Accessor.Packet.IMixinPlayerMoveC2SPacket;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.FireworkRocketItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

// this is going to take a while
@Beta
@Module.ModuleInterface(name = "Elytra Fly", type = Type.Movement, description = "Allows you to control Elytra")
public class ElytraFly extends Module {

    public ElytraFly() {

    }

    private ModeSetting mode = new ModeSetting("Mode", this)
            .add(new SubMode("Control"))
            .add(new SubMode("Boost"))
            .setDefault("Control");

    private NumberSetting speed = new NumberSetting("Speed", this, 2.5f, 0.1f, 10.0f, 1);
    private NumberSetting verticalSpeed = new NumberSetting("Vertical Speed", this, 1.0f, 0.1, 5.0f, 1);
    private BooleanSetting instantFirework = new BooleanSetting("Instant Firework", this, false);

    private float pitch;
    private FireworkRocketEntity fireworkRocketEntity;

    /**
     * @param event The PlayerTravelEvent containing movement data
     */
    @Subscribe
    public void onTravel(PlayerTravelEvent event) {
        if(isNullCheck()) return;
        if(!mc.player.isFallFlying()) return;
        if(event.getStage() != Event.Stage.Pre) return;

        switch (mode.getValue().getName()) {
            case "Control" -> {
                event.cancel();

                float forward = mc.player.input.movementForward;
                float strafe = mc.player.input.movementSideways;
                float yaw = mc.player.getYaw();
                if (forward == 0.0f && strafe == 0.0f) {
                    mc.player.setVelocity(new Vec3d(0f, mc.player.getVelocity().y, 0f));
                } else {
                    pitch = 12;
                    double rx = Math.cos(Math.toRadians(yaw + 90.0f));
                    double rz = Math.sin(Math.toRadians(yaw + 90.0f));
                    mc.player.setVelocity(new Vec3d(
                            ((forward * speed.getValue().floatValue() * rx) + (strafe * speed.getValue().floatValue() * rz)),
                            mc.player.getVelocity().y,
                            (forward * speed.getValue().floatValue() * rz) - (strafe * speed.getValue().floatValue() * rx)));
                }
                mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x, 0, mc.player.getVelocity().z));
                pitch = 0;
                if (mc.options.jumpKey.isPressed()) {
                    pitch = -51;
                    mc.player.setVelocity(new Vec3d(0f, verticalSpeed.getValue().floatValue(), 0f));
                } else if (mc.options.sneakKey.isPressed()) {
                    mc.player.setVelocity(new Vec3d(0f, -verticalSpeed.getValue().floatValue(), 0f));
                }
            }
            case "Boost" -> {
                event.cancel();
                mc.player.limbAnimator.setSpeed(0.0f);
                glideElytraVec(mc.player.getPitch());
                boolean boost = mc.options.jumpKey.isPressed();
                float yaw = mc.player.getYaw() * 0.017453292f;
                if (boost) {
                    double sin = -MathHelper.sin(yaw);
                    double cos = MathHelper.cos(yaw);
                    double motionX = sin * speed.getValue().floatValue() / 20.0f;
                    double motionZ = cos * speed.getValue().floatValue() / 20.0f;

                    mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x + motionX, mc.player.getVelocity().y, mc.player.getVelocity().z + motionZ));
                }
            }
        }
    }

    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if(isNullCheck()) return;

        if(event.getPacket() instanceof PlayerMoveC2SPacket packet && packet.changesLook() && mc.player.isFallFlying()) {
            if(mode.getValue().getName().equalsIgnoreCase("Control")) {
                if (mc.options.leftKey.isPressed()) {
                    ((IMixinPlayerMoveC2SPacket) packet).setYaw(packet.getYaw(0.0f) - 90.0f);
                }
                if (mc.options.rightKey.isPressed()) {
                    ((IMixinPlayerMoveC2SPacket) packet).setYaw(packet.getYaw(0.0f) + 90.0f);
                }
            }
            ((IMixinPlayerMoveC2SPacket) packet).setPitch(pitch);
        }
    }

    private void boostFirework() {
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof FireworkRocketItem) {
                slot = i;
                break;
            }
        }
        if (slot != -1) {
            int prev = mc.player.getInventory().selectedSlot;
            Leapfrog.INVENTORY.setClientSlot(slot);
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            Leapfrog.INVENTORY.setClientSlot(prev);
        }
    }

    /**
     * Tweaks the player’s velocity while gliding with an Elytra.
     *
     * Basically, this simulates how Elytra flight adjusts the player's movement based on pitch,
     * velocity, and status effects like Slow Falling.
     *
     * It modifies vertical and horizontal speed a bit to make the glide feel right —
     * adding lift when looking up, slowing descent if Slow Falling is active,
     * and applying some air resistance at the end.
     *
     * @param pitch the player's pitch angle in degrees (up/down look)
     */
    private void glideElytraVec(float pitch) {
        double d = 0.08;
        boolean bl = mc.player.getVelocity().y <= 0.0;
        if (bl && mc.player.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
            d = 0.01;
        }
        Vec3d vec3d4 = mc.player.getVelocity();
        Vec3d vec3d5 = getRotationVector(pitch, mc.player.getYaw());
        float f = pitch * 0.017453292f;
        double i = Math.sqrt(vec3d5.x * vec3d5.x + vec3d5.z * vec3d5.z);
        double j = vec3d4.horizontalLength();
        double k = vec3d5.length();
        double l = Math.cos(f);
        l = l * l * Math.min(1.0, k / 0.4);
        vec3d4 = mc.player.getVelocity().add(0.0, d * (-1.0 + l * 0.75), 0.0);
        double m;
        // if (vec3d4.y < 0.0 && i > 0.0)
        // {
        //    m = vec3d4.y * -0.1 * l;
        //    vec3d4 = vec3d4.add(vec3d5.x * m / i, m, vec3d5.z * m / i);
        // }
        if (f < 0.0f && i > 0.0) {
            m = j * (double) (-MathHelper.sin(f)) * 0.04;
            vec3d4 = vec3d4.add(-vec3d5.x * m / i, m * 3.2, -vec3d5.z * m / i);
        }
        // if (i > 0.0)
        // {
        //     vec3d4 = vec3d4.add((vec3d5.x / i * j - vec3d4.x) * 0.1, 0.0, (vec3d5.z / i * j - vec3d4.z) * 0.1);
        // }
        mc.player.setVelocity(vec3d4.multiply(0.9900000095367432, 0.9800000190734863, 0.9900000095367432));
    }

    /**
     * Returns a direction vector based on pitch and yaw, same as Entity#getRotationVector.
     *
     * Converts pitch and yaw angles (in degrees) into a normalized Vec3d representing
     * the direction the player/entity is facing.
     *
     * @param pitch vertical angle in degrees (positive down)
     * @param yaw horizontal angle in degrees (0 = south, increasing counterclockwise)
     * @return normalized direction vector
     */
    protected final Vec3d getRotationVector(float pitch, float yaw) {
        float f = pitch * 0.017453292f;
        float g = -yaw * 0.017453292f;
        float h = MathHelper.cos(g);
        float i = MathHelper.sin(g);
        float j = MathHelper.cos(f);
        float k = MathHelper.sin(f);
        return new Vec3d((double) (i * j), (double) (-k), (double) (h * j));
    }

    @Override
    public String getMetaData() {
        return this.mode.getValue().getName();
    }
}
