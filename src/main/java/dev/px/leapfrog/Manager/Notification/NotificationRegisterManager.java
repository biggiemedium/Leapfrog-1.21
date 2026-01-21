package dev.px.leapfrog.Manager.Notification;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Client.*;
import dev.px.leapfrog.Event.Client.ModuleToggleEvent;
import dev.px.leapfrog.Event.Network.ConnectEvent;
import dev.px.leapfrog.Event.Player.PlayerDeathEvent;
import dev.px.leapfrog.Event.Player.PlayerRespawnEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.Util.ADT.EntityTracker.Social.Relationship;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class NotificationRegisterManager extends SettingHolder {

    public NotificationRegisterManager() {
        Leapfrog.EVENT_BUS.register(this);
    }

    private BooleanSetting onToggle = new BooleanSetting("Module Toggle", this, false);
    private BooleanSetting onJoin = new BooleanSetting("Join", this, false); // display notification "Joined server x"

    /**
     * @see dev.px.leapfrog.mixin.Entity.MixinClientPlayerEntity#onRequestRespawn(CallbackInfo)
     */
    public final BooleanSetting onDeath = new BooleanSetting("On Death", this, true);

    private final BooleanSetting onSocialAdd = new BooleanSetting("Social Add", this, true);
    private final BooleanSetting onSocialRemove = new BooleanSetting("Social Remove", this, true);
    private final BooleanSetting onSocialUpdate = new BooleanSetting("Social Update", this, true);

    @Subscribe
    public void onServerJoin(ConnectEvent event) {
        if (onJoin.getValue()) {
            String address = event.getAddress() != null ? event.getAddress() : "Unknown";
            Leapfrog.NOTIFICATION.dropdown("Server", "Joined server " + address, 4);
        }
    }

    @Subscribe
    public void onToggle(ModuleToggleEvent event) {
        if (onToggle.getValue()) {
            String status = event.getModule().isToggled() ? "On" : "Off";
            Leapfrog.NOTIFICATION.side(event.getModule().getName(), "Toggled " + status, 3);
        }
    }

    @Subscribe
    public void onSocialAdd(AddSocialProfileEvent event) {
        if (!onSocialAdd.getValue()) return;

        String relationName = getRelationshipName(event.getRelationship());

        Leapfrog.NOTIFICATION.side("Social", event.getName() + " added as " + relationName, 3);
    }

    @Subscribe
    public void onSocialRemove(RemoveSocialProfileEvent event) {
        if (!onSocialRemove.getValue()) return;

        String relationName = getRelationshipName(event.getPreviousRelationship());

        Leapfrog.NOTIFICATION.side("Social", event.getName() + " removed (was " + relationName + ")", 3);
    }

    @Subscribe
    public void onSocialUpdate(UpdateSocialProfileEvent event) {
        if (!onSocialUpdate.getValue()) return;

        String oldName = getRelationshipName(event.getOldRelationship());
        String newName = getRelationshipName(event.getNewRelationship());

        Leapfrog.NOTIFICATION.side("Social",
                event.getName() + " updated: " + oldName + " → " + newName, 3);
    }

    private String getRelationshipName(Relationship relationship) {
        return switch (relationship) {
            case FRIEND -> "Friend";
            case COOL -> "Cool";
            case NEUTRAL -> "Neutral";
            case AVOID -> "Avoid";
            case HOSTILE -> "Hostile";
        };
    }

    public final class DeathContext {
        private static DamageSource lastDamageSource;

        public static void setLastDamageSource(DamageSource source) {
            lastDamageSource = source;
        }

        public static DamageSource consume() {
            DamageSource src = lastDamageSource;
            lastDamageSource = null;
            return src;
        }
    }
}
