package dev.px.leapfrog.mixin.Enchantment;

import dev.px.leapfrog.Event.Player.PlayerCurseOfBindingEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Exploit.AntiBindingCurse;
import dev.px.leapfrog.Util.Global;
import net.minecraft.component.ComponentType;
import net.minecraft.component.EnchantmentEffectComponentTypes;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public class MixinEnchantmentHelper {

    /**
     * Fires event for binding curse check
     */
    @Inject(
            method = "hasAnyEnchantmentsWith",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void onHasBindingCurse(ItemStack stack, ComponentType<?> componentType, CallbackInfoReturnable<Boolean> cir) {
        if (componentType == EnchantmentEffectComponentTypes.PREVENT_ARMOR_CHANGE && stack != null && !stack.isEmpty()) {
            if (Global.mc != null && Global.mc.player != null) {
                PlayerEntity player = Global.mc.player;

                PlayerCurseOfBindingEvent event = new PlayerCurseOfBindingEvent(player, stack, null);
                Leapfrog.EVENT_BUS.post(event);

                if (event.isCancelled()) {
                    cir.setReturnValue(false);
                }
            }
        }
    }
}
