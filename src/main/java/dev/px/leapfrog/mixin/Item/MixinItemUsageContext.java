package dev.px.leapfrog.mixin.Item;

import dev.px.leapfrog.Leapfrog;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static dev.px.leapfrog.Util.Global.mc;

@Mixin(ItemUsageContext.class)
public class MixinItemUsageContext {

    @Inject(method = "getStack", at = @At("RETURN"), cancellable = true)
    public void hookGetStack(CallbackInfoReturnable<ItemStack> cir) {
        if (mc.player != null && cir.getReturnValue().equals(mc.player.getMainHandStack()) && Leapfrog.INVENTORY.isDesynced()) {
            cir.setReturnValue(Leapfrog.INVENTORY.getServerItem());
        }
    }

}
