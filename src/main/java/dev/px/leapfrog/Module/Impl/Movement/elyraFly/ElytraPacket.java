package dev.px.leapfrog.Module.Impl.Movement.elyraFly;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerTravelEvent;
import dev.px.leapfrog.Module.Impl.Movement.ElytraFly;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class ElytraPacket extends Mode<ElytraFly> {

    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public ElytraPacket(String name, ElytraFly parent) {
        super(name, parent);
    }

    private NumberSetting speed = new NumberSetting("Speed", this, 2.5, 0.1, 8.0, 1);
    private NumberSetting vSpeed = new NumberSetting("Vertical Speed", this, 1, 0.1, 4.0, 1);

    @Subscribe
    public void onTravel(PlayerTravelEvent event) {
        if(isNullCheck()) return;
        if(!mc.player.isFallFlying() || !(mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA)) return;
        event.cancel();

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

            mc.player.setVelocity(new Vec3d(
                    mc.player.getVelocity().x + motionX,
                    mc.player.getVelocity().y,
                    mc.player.getVelocity().z + motionZ)
            );

        }
    }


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

    protected final Vec3d getRotationVector(float pitch, float yaw) {
        float f = pitch * 0.017453292f;
        float g = -yaw * 0.017453292f;
        float h = MathHelper.cos(g);
        float i = MathHelper.sin(g);
        float j = MathHelper.cos(f);
        float k = MathHelper.sin(f);
        return new Vec3d((double) (i * j), (double) (-k), (double) (h * j));
    }

}
