package dev.px.leapfrog.mixin. GUI. Chat;

import com.llamalad7.mixinextras.sugar.Local;
import dev.px.leapfrog. Leapfrog;
import dev.px.leapfrog. Module. Impl.Visual. ChatAdjustments;
import net.minecraft.client.MinecraftClient;
import net. minecraft.client.gui.DrawContext;
import net.minecraft. client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import org.spongepowered. asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered. asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm. mixin.injection.Inject;
import org.spongepowered.asm.mixin. injection.ModifyArg;
import org. spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud. class)
public class MixinChatHudInteractable {

    @Shadow
    @Final
    private MinecraftClient client;

    @Unique
    private ChatAdjustments chatModule;

    @Unique
    private DrawContext capturedContext;

    @Unique
    private ChatHudLine. Visible capturedLine;

    @Unique
    private int capturedY;

    @Unique
    private int capturedColor;

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;III)I",
                    shift = At.Shift.BEFORE
            )
    )
    private void captureBeforeDraw(
            DrawContext context,
            int currentTick,
            int mouseX,
            int mouseY,
            boolean focused,
            CallbackInfo ci,
            @Local ChatHudLine.Visible visible
    ) {
        this.capturedContext = context;
        this.capturedLine = visible;
    }

    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;III)I"
            ),
            index = 3
    )
    private int captureAndModifyY(int y) {
        this.capturedY = y;
        return y;
    }

    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;III)I"
            ),
            index = 4
    )
    private int captureColor(int color) {
        this.capturedColor = color;
        return color;
    }

    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;III)I"
            ),
            index = 2
    )
    private int modifyX(int x) {
        ChatAdjustments module = getChatModule();
        if (module. isToggled() && module.shouldRenderHeads()) {
            return x + module.getHeadOffset();
        }
        return x;
    }

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;III)I",
                    shift = At. Shift.AFTER
            )
    )
    private void drawHeadAfterText(CallbackInfo ci) {
        ChatAdjustments module = getChatModule();

        if (module.isToggled() && module.shouldRenderHeads() && capturedContext != null && capturedLine != null) {
            module.currentLine = capturedLine;
            module.beforeDrawMessage(capturedContext, capturedY, capturedColor);
            module.afterDrawMessage();

            capturedContext = null;
            capturedLine = null;
        }
    }

    @Unique
    private ChatAdjustments getChatModule() {
        if (chatModule == null) {
            chatModule = (ChatAdjustments) Leapfrog.MODULE.getModule(ChatAdjustments.class);
        }
        return chatModule;
    }
}