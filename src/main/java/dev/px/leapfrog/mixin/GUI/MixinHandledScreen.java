package dev.px.leapfrog. mixin.GUI;

import dev.px.leapfrog. Module. Impl. Visual. ShulkerViewer;
import dev.px.leapfrog. UI.Game.FakeShulkerScreen;
import net.minecraft. client.gui.DrawContext;
import net.minecraft. client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm. mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm. mixin.injection.Inject;
import org.spongepowered.asm.mixin. injection.callback.CallbackInfo;

@Mixin(HandledScreen. class)
public abstract class MixinHandledScreen<T extends ScreenHandler> {

    @Shadow
    protected Slot focusedSlot;

    @Shadow
    protected T handler;

    /**
     * Cancel tooltip rendering for shulker boxes when inventory mode is enabled
     */
    @Inject(method = "drawMouseoverTooltip", at = @At("HEAD"), cancellable = true)
    private void cancelShulkerTooltip(DrawContext context, int x, int y, CallbackInfo ci) {
        // Check if the module is enabled and inventory setting is on
        if (ShulkerViewer.INSTANCE == null || !ShulkerViewer.INSTANCE.isToggled() || !ShulkerViewer.INSTANCE.inventory.getValue()) {
            return;
        }

        // Cancel tooltip if hovering over a shulker box
        if (this.handler.getCursorStack().isEmpty() && this.focusedSlot != null && this.focusedSlot. hasStack()) {
            ItemStack itemStack = this.focusedSlot.getStack();

            if (ShulkerViewer.INSTANCE. isShulkerBox(itemStack) && itemStack.contains(DataComponentTypes.CONTAINER)) {
                ci.cancel(); // Cancel the tooltip rendering
            }
        }
    }

    /**
     * Render FakeShulkerScreen after everything else (on top)
     */
    @Inject(method = "render", at = @At("RETURN"))
    private void renderShulkerPreview(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        // Check if the module is enabled and inventory setting is on
        if (ShulkerViewer. INSTANCE == null || !ShulkerViewer.INSTANCE.isToggled() || !ShulkerViewer.INSTANCE.inventory.getValue()) {
            FakeShulkerScreen.clearInventoryMode();
            return;
        }

        // Only show if cursor stack is empty and we're hovering over a slot with an item
        if (this.handler.getCursorStack().isEmpty() && this.focusedSlot != null && this.focusedSlot.hasStack()) {
            ItemStack itemStack = this. focusedSlot.getStack();

            // Check if it's a shulker box with contents
            if (ShulkerViewer.INSTANCE.isShulkerBox(itemStack) && itemStack.contains(DataComponentTypes. CONTAINER)) {
                FakeShulkerScreen.setShulkerAtCursor(itemStack, mouseX, mouseY);
                FakeShulkerScreen.renderInventoryPreview(context, mouseX, mouseY);
                return;
            }
        }

        FakeShulkerScreen.clearInventoryMode();
    }
}