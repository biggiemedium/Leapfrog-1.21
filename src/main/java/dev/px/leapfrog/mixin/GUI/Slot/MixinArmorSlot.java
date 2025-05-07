package dev.px.leapfrog.mixin.GUI.Slot;

import dev.px.leapfrog.Event.Player.PlayerCurseOfBindingEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Exploit.AntiBindingCurse;
import net.minecraft.component.EnchantmentEffectComponentTypes;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.inventory.Inventory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * net.minecraft.screen.slot.ArmorSlot
 */
@Mixin(targets = "net.minecraft.screen.slot.ArmorSlot")
public abstract class MixinArmorSlot extends Slot {

    @Shadow @Final
    private LivingEntity entity;

    public MixinArmorSlot(Inventory inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }


    /**
     * Fires event for binding curse prevention
     */
    @Inject(
            method = "canTakeItems",
            at = @At("HEAD"),
            cancellable = true
    )
    public void onCanTakeItems(PlayerEntity playerEntity, CallbackInfoReturnable<Boolean> cir) {
        ItemStack itemStack = this.getStack();

        if (!itemStack.isEmpty() && !playerEntity.isCreative() &&
                EnchantmentHelper.hasAnyEnchantmentsWith(itemStack, EnchantmentEffectComponentTypes.PREVENT_ARMOR_CHANGE)) {

            PlayerCurseOfBindingEvent event = new PlayerCurseOfBindingEvent(playerEntity, itemStack, this);
            Leapfrog.EVENT_BUS.post(event);

            if (event.isCancelled()) {
                cir.setReturnValue(true);
            }
        }
    }

}
