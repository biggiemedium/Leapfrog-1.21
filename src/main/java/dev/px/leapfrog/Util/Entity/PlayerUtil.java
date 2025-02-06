package dev.px.leapfrog.Util.Entity;

import dev.px.leapfrog.Util.Global;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.SwordItem;

public class PlayerUtil implements Global {

    public static float getHealth(PlayerEntity player) {
        return player.getHealth() + player.getAbsorptionAmount();
    }

    public static boolean isHoldingWeapon(boolean includeBow) {
        if(mc.player.getMainHandStack().getItem() instanceof AxeItem) {
            return true;
        }
        if(mc.player.getMainHandStack().getItem() instanceof SwordItem) {
            return true;
        }
        if(mc.player.getMainHandStack().getItem() instanceof BowItem) {
            return includeBow;
        }
        return false;
    }

}
