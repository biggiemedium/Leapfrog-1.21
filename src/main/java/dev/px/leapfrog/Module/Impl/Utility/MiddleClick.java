package dev.px.leapfrog.Module. Impl. Utility;

import com.google.common.eventbus.Subscribe;
import dev. px.leapfrog.Event.Input.InputMouseClickEvent;
import dev.px. leapfrog. Leapfrog;
import dev.px.leapfrog. Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting. Impl.BooleanSetting;
import dev.px.leapfrog.Setting. Impl.ModeSetting;
import dev.px.leapfrog.Setting. Impl.SubMode;
import dev.px.leapfrog. Util.ADT.EntityTracker. Social. Relationship;
import dev.px.leapfrog.Util. Render.ChatUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft. item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util. Formatting;
import net.minecraft. util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net. minecraft.util.hit.HitResult;

@Module. ModuleInterface(name = "Middle Click", type = Type. Utility, description = "Does action on middle click")
public class MiddleClick extends Module {

    private final BooleanSetting pearl = new BooleanSetting("Pearl", this, false);
    private final BooleanSetting social = new BooleanSetting("Social", this, false);
    private final ModeSetting relationMode = new ModeSetting("Relation Mode", this, () -> ! social.getValue())
            .add(new SubMode("Friend"))
            .add(new SubMode("Cool"))
            .add(new SubMode("Neutral"))
            .add(new SubMode("Avoid"))
            .add(new SubMode("Hostile"))
            .setDefault("Friend");
    private final BooleanSetting firework = new BooleanSetting("Firework", this, false);

    @Subscribe
    public void onInput(InputMouseClickEvent event) {
        if(isNullCheck()) return;
        if(mc.interactionManager == null) return;

        if(event.getButton() == 2) {
            if(social.getValue()) {
                if(mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.ENTITY) {
                    EntityHitResult hitResult = (EntityHitResult) mc.crosshairTarget;
                    if(hitResult.getEntity() instanceof PlayerEntity player) {
                        String playerName = player.getGameProfile().getName();
                        String mode = relationMode.getValue().getName();

                        switch(mode) {
                            case "Friend" -> handleRelationToggle(playerName, Relationship. FRIEND, "Friend", Formatting.GREEN);
                            case "Cool" -> handleRelationToggle(playerName, Relationship. COOL, "Cool", Formatting.AQUA);
                            case "Neutral" -> handleRelationToggle(playerName, Relationship.NEUTRAL, "Neutral", Formatting.GRAY);
                            case "Avoid" -> handleRelationToggle(playerName, Relationship.AVOID, "Avoid", Formatting.YELLOW);
                            case "Hostile" -> handleRelationToggle(playerName, Relationship.HOSTILE, "Hostile", Formatting. DARK_RED);
                        }
                    }
                }
            }

            if(pearl.getValue()) {
                int slot = -1;
                for (int i = 0; i < 9; i++) {
                    ItemStack stack = mc.player.getInventory().getStack(i);
                    if (stack. getItem() == Items.ENDER_PEARL) {
                        slot = i;
                        break;
                    }
                }
                if (slot != -1) {
                    int prev = mc.player.getInventory().selectedSlot;
                    Leapfrog.INVENTORY.setClientSlot(slot);
                    mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                    Leapfrog.INVENTORY. setClientSlot(prev);
                }
            }

            if(firework.getValue()) {
                int slot = -1;
                for (int i = 0; i < 9; i++) {
                    ItemStack stack = mc.player.getInventory().getStack(i);
                    if (stack.getItem() == Items.FIREWORK_ROCKET) {
                        slot = i;
                        break;
                    }
                }
                if (slot != -1) {
                    int prev = mc.player.getInventory().selectedSlot;
                    Leapfrog.INVENTORY.setClientSlot(slot);
                    mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                    Leapfrog. INVENTORY.setClientSlot(prev);
                }
            }
        }
    }

    /**
     * Handles toggling a relationship for a player
     * If they have the target relation, remove them (make untracked/neutral)
     * If they have a different relation or are untracked, set to target relation
     */
    private void handleRelationToggle(String playerName, Relationship targetRelation, String relationName, Formatting color) {
        // Check if player is tracked
        if (!Leapfrog.SOCIAL.isTracked(playerName)) {
            // Not tracked - add with target relation
            Leapfrog.SOCIAL.setRelation(playerName, targetRelation);
            ChatUtil.message()
                    .prefix("Social")
                    .text("Set ")
                    .text(playerName, color)
                    . text(" as " + relationName)
                    .send();
            return;
        }

        // Player is tracked - check their current relation
        Relationship currentRelation = Leapfrog. SOCIAL.getRelation(playerName);

        if (currentRelation == targetRelation) {
            // They already have this relation - remove them
            Leapfrog.SOCIAL.removeProfile(playerName);
            ChatUtil.message()
                    .prefix("Social")
                    .text("Removed ")
                    . text(playerName, Formatting.RED)
                    . text(" (was " + relationName + ")")
                    .send();
        } else {
            // They have a different relation - update to target
            Leapfrog.SOCIAL.setRelation(playerName, targetRelation);
            ChatUtil.message()
                    .prefix("Social")
                    .text("Set ")
                    .text(playerName, color)
                    . text(" as " + relationName)
                    .send();
        }
    }
}