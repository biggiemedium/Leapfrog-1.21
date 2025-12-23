package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Sound.SoundEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;

@Module.ModuleInterface(name = "Anti Sound", type = Type.Utility, description = "Doesn't render sounds")
public class AntiSound extends Module {

    private BooleanSetting wither = new BooleanSetting("Wither", this, true); // summoning + mob sounds

    // Explosion
    private BooleanSetting explosion = new BooleanSetting("Explosion", this, true);
    private BooleanSetting crystalExplosion = new BooleanSetting("Crystal", this, true,
            () -> !explosion.getValue());
    private final BooleanSetting tntExplosion = new BooleanSetting("TNT", this, true,
                    () -> !explosion.getValue());
    private final BooleanSetting bedExplosion = new BooleanSetting("Bed", this, true,
                    () -> !explosion.getValue());
    private final BooleanSetting respawnAnchorExplosion = new BooleanSetting("Respawn Anchor", this, true,
                    () -> !explosion.getValue());
    private final BooleanSetting creeperExplosion = new BooleanSetting("Creeper", this, true,
                    () -> !explosion.getValue());

    // player
    private final BooleanSetting playerHurt = new BooleanSetting("Player Hurt", this, false);
    private final BooleanSetting playerDeath = new BooleanSetting("Player Death", this, false);
    private final BooleanSetting armorEquip = new BooleanSetting("Armor Equip", this, false);

    // block + world
    private final BooleanSetting piston = new BooleanSetting("Piston", this, false);
    private final BooleanSetting door = new BooleanSetting("Door", this, false);
    private final BooleanSetting chest = new BooleanSetting("Chest", this, false);

    @Subscribe
    public void onSound(SoundEvent event) {
        String soundId = event.getSound().getId().toString();

        // Wither sounds
        if (wither.getValue() && (soundId.contains("entity.wither.spawn") || soundId.contains("entity.wither.ambient"))) {
            event.cancel();
            return;
        }

        // Explosions
        if (explosion.getValue() && soundId.contains("entity.generic.explode")) {
            event.cancel();
            return;
        }
        if (!explosion.getValue()) {
            if ((crystalExplosion.getValue() && soundId.contains("entity.end_crystal.explode")) ||
                    (tntExplosion.getValue() && soundId.contains("block.tnt.explode")) ||
                    (bedExplosion.getValue() && soundId.contains("block.bed.explode")) ||
                    (respawnAnchorExplosion.getValue() && soundId.contains("block.respawn_anchor.explode")) ||
                    (creeperExplosion.getValue() && soundId.contains("entity.creeper.death"))) {
                event.cancel();
                return;
            }
        }

        // Player sounds
        if ((playerHurt.getValue() && soundId.contains("entity.player.hurt")) ||
                (playerDeath.getValue() && soundId.contains("entity.player.death")) ||
                (armorEquip.getValue() && soundId.contains("item.armor.equip"))) {
            event.cancel();
            return;
        }

        // Block + world sounds
        if ((piston.getValue() && soundId.contains("block.piston")) ||
                (door.getValue() && soundId.contains("block.wooden_door.open")) ||
                (chest.getValue() && soundId.contains("block.chest.open"))) {
            event.cancel();
        }
    }

}
