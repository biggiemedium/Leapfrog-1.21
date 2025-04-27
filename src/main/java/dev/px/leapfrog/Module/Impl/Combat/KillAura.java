package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerUpdateEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Game.Entity.TargetManager;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

@Module.ModuleInterface(name = "Kill Aura", type = Type.Combat, description = "Attacks entities")
public class KillAura extends Module {

    private BooleanSetting players = new BooleanSetting("Players", this, true);
    private BooleanSetting hostiles = new BooleanSetting("Hostiles", this, false);
    private final BooleanSetting passives = new BooleanSetting("Passives", this, false);
    private ModeSetting targetMode = new ModeSetting("Target Mode", this)
            .add(new SubMode("Closest"))
            .add(new SubMode("Weak"))
            .add(new SubMode("Strong"))
            .setDefault("Closest");

    private final BooleanSetting lineOfSight = new BooleanSetting("Line of Sight", this, true);
    private final NumberSetting range = new NumberSetting("Range", this, 4.5, 1.0, 6.0, 0.1);


    /**
     * Current target entity
     */
    private LivingEntity currentTarget = null;

    public KillAura() {

    }

    @Subscribe
    public void onUpdate(PlayerUpdateEvent event) {
        if(isNullCheck()) return;
        updateTarget();
        if(this.currentTarget == null) return;

    }

    /**
     * Updates the current target based on settings
     */
    private void updateTarget() {

    }

}
