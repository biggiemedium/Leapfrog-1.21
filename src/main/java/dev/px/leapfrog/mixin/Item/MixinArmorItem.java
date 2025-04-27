package dev.px.leapfrog.mixin.Item;

import dev.px.leapfrog.Event.Player.PlayerCurseOfBindingEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.component.EnchantmentEffectComponentTypes;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Equipment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorItem.class)
public abstract class MixinArmorItem extends Item implements Equipment {

    public MixinArmorItem(Settings settings) {
        super(settings);
    }

    /**
     * Inject at the HEAD of use method to directly provide our implementation
     */
    @Inject(
            method = "use",
            at = @At("HEAD"),
            cancellable = true
    )
    public void onUse(World world, PlayerEntity user, Hand hand, CallbackInfoReturnable<TypedActionResult<ItemStack>> cir) {
        ItemStack itemStack = user.getStackInHand(hand);
        EquipmentSlot equipmentSlot = user.getPreferredEquipmentSlot(itemStack);

        if (!user.canUseSlot(equipmentSlot)) {
            cir.setReturnValue(TypedActionResult.pass(itemStack));
            return;
        }

        ItemStack equippedStack = user.getEquippedStack(equipmentSlot);
        boolean hasCurseOfBinding = EnchantmentHelper.hasAnyEnchantmentsWith(
                equippedStack,
                EnchantmentEffectComponentTypes.PREVENT_ARMOR_CHANGE
        );

        // Only process curse of binding bypass if needed
        if (hasCurseOfBinding && !user.isCreative() && !ItemStack.areEqual(itemStack, equippedStack)) {
            PlayerCurseOfBindingEvent event = new PlayerCurseOfBindingEvent(user, equippedStack, null);
            Leapfrog.EVENT_BUS.post(event);

            if (event.isCancelled()) {
                // Bypass curse of binding if our event is cancelled
                if (!world.isClient()) {
                    user.incrementStat(Stats.USED.getOrCreateStat(this));
                }

                ItemStack returnStack = equippedStack.isEmpty() ? itemStack : equippedStack.copyAndEmpty();
                ItemStack equipStack = user.isCreative() ? itemStack.copy() : itemStack.copyAndEmpty();
                user.equipStack(equipmentSlot, equipStack);
                cir.setReturnValue(TypedActionResult.success(returnStack, world.isClient()));
                return;
            }
        }

        // Let vanilla code handle the rest
    }
}
