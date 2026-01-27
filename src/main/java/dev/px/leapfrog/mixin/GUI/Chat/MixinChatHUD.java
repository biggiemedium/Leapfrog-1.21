package dev.px. leapfrog.mixin.GUI. Chat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.px.leapfrog.Event.Game.Chat.ChatReceiveEvent;
import dev.px. leapfrog.Event. Render.RenderChatBackgroundEvent;
import dev.px. leapfrog.Leapfrog;
import dev.px.leapfrog.Module. Impl.Visual. ChatAdjustments;
import dev.px.leapfrog.Module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft. client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.text.Text;
import org.spongepowered. asm.mixin. Mixin;
import org.spongepowered.asm. mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm. mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org. spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.util.List;

@Mixin(ChatHud.class)
public class MixinChatHUD {

    @Shadow
    private List<ChatHudLine. Visible> visibleMessages;

    @Unique
    private Module chatModule;

    // Chat Background
    @Unique
    private DrawContext capturedContext;

    @Unique
    private int minX = Integer.MAX_VALUE;
    @Unique
    private int minY = Integer.MAX_VALUE;
    @Unique
    private int maxX = Integer.MIN_VALUE;
    @Unique
    private int maxY = Integer.MIN_VALUE;

    @Unique
    private int backgroundColor = 0;

    @Unique
    private int linesProcessed = 0;


    @Inject(method = "addMessage(Lnet/minecraft/text/Text;)V", at = @At("HEAD"), cancellable = true)
    private void onReceiveMessage(Text message, CallbackInfo ci) {
        String messageStr = message.getString();
        String sender = "Unknown";
        ChatReceiveEvent. MessageType type = ChatReceiveEvent.MessageType.CHAT;

        if(messageStr.startsWith("<")) {
            int endIndex = messageStr.indexOf(">");
            if(endIndex != -1) {
                sender = messageStr.substring(1, endIndex);
                type = ChatReceiveEvent.MessageType. CHAT;
            }
        } else if(messageStr.startsWith("[Server]")) {
            sender = "Server";
            type = ChatReceiveEvent.MessageType. SYSTEM;
        } else if(messageStr.contains("whispers to you: ")) {
            sender = messageStr.substring(0, messageStr.indexOf(" whispers"));
            type = ChatReceiveEvent.MessageType.WHISPER;
        }

        ChatReceiveEvent event = new ChatReceiveEvent(message, sender, type);
        Leapfrog.EVENT_BUS.post(event);

        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "render",
            at = @At("HEAD")
    )
    private void resetBounds(DrawContext context, int currentTick, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        this.capturedContext = context;
        this.minX = Integer.MAX_VALUE;
        this.minY = Integer.MAX_VALUE;
        this.maxX = Integer.MIN_VALUE;
        this.maxY = Integer.MIN_VALUE;
        this.linesProcessed = 0;
    }

    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"
            ),
            index = 0
    )
    private int captureX(int x) {
        minX = Math.min(minX, x);
        return x;
    }

    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"
            ),
            index = 1
    )
    private int captureY(int y) {
        minY = Math.min(minY, y);
        return y;
    }

    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"
            ),
            index = 2
    )
    private int captureEndX(int endX) {
        maxX = Math.max(maxX, endX);
        return endX;
    }

    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"
            ),
            index = 3
    )
    private int captureEndY(int endY) {
        maxY = Math.max(maxY, endY);
        return endY;
    }

    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"
            ),
            index = 4
    )
    private int modifyChatBackgroundColor(int originalColor) {
        // Save the background color from the first line
        if (linesProcessed == 0) {
            backgroundColor = originalColor;
        }
        linesProcessed++;

        // Return transparent to hide individual line backgrounds
        return 0;
    }

    // Inject at the RETURN of the render method to draw once at the end
    @Inject(
            method = "render",
            at = @At("RETURN")
    )
    private void renderCombinedBackground(DrawContext context, int currentTick, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        // Only render if we processed at least one line
        if (linesProcessed > 0 && minX != Integer.MAX_VALUE) {
            int width = maxX - minX;
            int height = maxY - minY;

            RenderChatBackgroundEvent event = new RenderChatBackgroundEvent(
                    context.getMatrices(),
                    minX, minY, width, height,
                    backgroundColor
            );

            Leapfrog.EVENT_BUS.post(event);
        }
    }

    // == Chat Heads ==

    @ModifyExpressionValue(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/math/MathHelper;ceil(F)I"
            )
    )
    private int expandChatWidth(int width) {
        ChatAdjustments module = getChatModule();
        return module.modifyChatWidth(width);
    }

    @Unique
    private ChatAdjustments getChatModule() {
        if (chatModule == null) {
            chatModule = Leapfrog.MODULE. getModule(ChatAdjustments. class);
        }
        return (ChatAdjustments) chatModule;
    }
}