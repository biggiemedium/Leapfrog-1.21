package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Game.InventoryManager;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.RotationModule;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Math.timer.Timer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;

/**
 * @author hockey18
 * https://github.com/pisun6666/shoreline-main/blob/master/src/main/java/net/shoreline/client/impl/module/combat/AutoXPModule.java
 */
@Module.ModuleInterface(name = "Auto XP", type = Type.Combat, description = "Places XP Bottles at feet")
public class AutoXP extends RotationModule {

    private BooleanSetting rotate = new BooleanSetting("Rotate", this, true);
    private BooleanSetting duraCheck = new BooleanSetting("Durability Check", this, true);
    private NumberSetting delay = new NumberSetting("Delay", this, 1.0f, 1.0f, 10.0f, 1);
    private BooleanSetting swing = new BooleanSetting("Swing", this, false);

    private Timer timer = new Timer();

    public AutoXP() {
        super(850);
    }

    @Override
    protected void onDisable() {
        Leapfrog.INVENTORY.syncToClient();
    }

    @Subscribe
    public void onPlayerUpdate(PlayerTickEvent event) {
        if (mc.player == null || !timer.passed(delay.getValue().longValue())) return;
        if (duraCheck.getValue() && areItemsFullDura(mc.player)) {
            onDisable();
            return;
        }

        int prev = mc.player.getInventory().selectedSlot;
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof ExperienceBottleItem) {
                slot = i;
                break;
            }
        }
        if (slot == -1) {
            onDisable();
            return;
        }
        Leapfrog.INVENTORY.setSlot(slot);
        float targetYaw = mc.player.getYaw();
        float targetPitch = 90f;

        if (rotate.getValue()) {
            setRotation(targetYaw, targetPitch);
            if (isRotationBlocked()) return;
        }
        this.sendSequencedPacket(id -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, id, targetYaw, targetPitch));
        if (swing.getValue()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }
        Leapfrog.INVENTORY.syncToClient();
        timer.reset();
    }

    public static boolean areItemsFullDura(PlayerEntity player) {
        if (!isItemFullDura(player.getMainHandStack()) || !isItemFullDura(player.getOffHandStack())) {
            return false;
        }

        for (ItemStack stack : player.getArmorItems()) {
            if (!isItemFullDura(stack)) {
                return false;
            }
        }

        return true;
    }

    private static boolean isItemFullDura(ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        int maxDura = stack.getMaxDamage();
        int currentDura = stack.getDamage();
        return currentDura == 0 || maxDura == 0;
    }

    @Override
    public String getMetaData() {
        return String.valueOf(Leapfrog.INVENTORY.count(Items.EXPERIENCE_BOTTLE));
    }
}
