package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Game.KeyPressEvent;
import dev.px.leapfrog.Event.Input.InputMouseClickEvent;
import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Util.Render.ChatUtil;
import it.unimi.dsi.fastutil.booleans.BooleanSet;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

@Module.ModuleInterface(name = "Middle Click", type = Type.Utility, description = "Does action on middle click")
public class MiddleClick extends Module {

    private BooleanSetting pearl = new BooleanSetting("Pearl", this, false);
    private BooleanSetting friend = new BooleanSetting("Add Friend", this, false);
    private BooleanSetting firework = new BooleanSetting("Firework", this, false);

    @Subscribe
    public void onInput(InputMouseClickEvent event) {
        if(isNullCheck()) return;
        if(mc.interactionManager == null) return;

        if(event.getButton() == 2) {
            if(friend.getValue()) {
                if(mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.ENTITY) {
                    EntityHitResult hitResult = (EntityHitResult) mc.crosshairTarget;
                    if(hitResult.getEntity() instanceof PlayerEntity player) {
                        String playerName = player.getGameProfile().getName();

                        if(Leapfrog.SOCIAL.isFriend(playerName)) {
                            Leapfrog.SOCIAL.removeFriend(playerName);
                            ChatUtil.message()
                                    .prefix("Friends")
                                    .text("Removed ")
                                    .text(playerName, Formatting.RED)
                                    .text(" from friends list")
                                    .send();
                        } else {
                            Leapfrog.SOCIAL.addFriend(playerName);
                            ChatUtil.message()
                                    .prefix("Friends")
                                    .text("Added ")
                                    .text(playerName, Formatting.GREEN)
                                    .text(" to friends list")
                                    .send();
                        }
                    }
                }
            }

            if(pearl.getValue()) {
                int slot = -1;
                for (int i = 0; i < 9; i++) {
                    ItemStack stack = mc.player.getInventory().getStack(i);
                    if (stack.getItem() == Items.ENDER_PEARL) {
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
                Leapfrog.INVENTORY.setClientSlot(prev);
            }
        }
    }
}
