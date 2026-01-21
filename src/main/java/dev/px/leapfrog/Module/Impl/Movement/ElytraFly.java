package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerTravelEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.elyraFly.ElytraBounce;
import dev.px.leapfrog.Module.Impl.Movement.elyraFly.ElytraControl;
import dev.px.leapfrog.Module.Impl.Movement.elyraFly.ElytraPacket;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.RotationModule;
import dev.px.leapfrog.Module.api.SubType;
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
@Module.ModuleInterface(name = "Elytra Fly", type = Type.Movement, subType = SubType.FLIGHT, description = "Allows you to control Elytra")
public class ElytraFly extends RotationModule {

    public ElytraFly() {

    }

    private ModeSetting mode = new ModeSetting("Mode", this)
            .add(new ElytraBounce("Bounce", this))
            .add(new ElytraControl("Control", this))
            .add(new ElytraControl("Control2", this))
            .add(new ElytraPacket("Packet", this))
            .setDefault("Control");



    @Override
    public String getMetaData() {
        return this.mode.getValue().getName();
    }
}
