package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Network.PlayerDisconnectEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Module.Impl.Movement.flight.OldNCPFlight;
import dev.px.leapfrog.Module.Impl.Movement.flight.VanillaFlight;
import dev.px.leapfrog.Module.Impl.Movement.flight.NCPFlight;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Util.Release.Beta;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;

@Beta
@Module.ModuleInterface(name = "Flight", type = Type.Movement, description = "Lets you fly")
public class Flight extends Module {

    public Flight() {

    }

    private ModeSetting mode = new ModeSetting("Mode", this)
            .add(new VanillaFlight("Vanilla", this))
            .add(new NCPFlight("NCP", this))
            .add(new OldNCPFlight("Old NCP", this))
            .setDefault("Vanilla");

    private final BooleanSetting disableOnTeleport = new BooleanSetting("Disable on Teleport", this, false);
    private final BooleanSetting viewBobbing = new BooleanSetting("View Bobbing", this, false);
    private final BooleanSetting fakeDamage = new BooleanSetting("Fake Damage", this, false);
    private final BooleanSetting smoothCamera = new BooleanSetting("Smooth Camera", this, false);
    private final BooleanSetting dragon = new BooleanSetting("Visual Dragon", this, false);

    private EnderDragonEntity entityDragon;
    private boolean teleported;

    @Override
    protected void onEnable() {
        if (fakeDamage.getValue() && mc.player.age > 1) {
        //    PlayerUtil.fakeDamage();
        }

        teleported = false;
    }

    @Override
    protected void onDisable() {
        if (entityDragon != null) {
            mc.world.removeEntity(entityDragon.getId(), Entity.RemovalReason.DISCARDED);
            entityDragon = null;
        }

       // mc.timer.timerSpeed = 1.0F;
    }

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if(event.getStage() == Event.Stage.Pre) {

        }
    }

    @Subscribe
    public void onDisconnect(PlayerDisconnectEvent event) {
        this.toggle();
    }

    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        this.toggle();
    }

}
