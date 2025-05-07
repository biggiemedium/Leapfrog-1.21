package dev.px.leapfrog.mixin.GUI.Chat;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.command.CommandSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Mixin for adding custom command suggestions to chat input
 */
@Mixin(ChatInputSuggestor.class)
public abstract class MixinChatInputSuggestor {

    @Shadow @Final private TextFieldWidget textField;
    @Shadow private CompletableFuture<Suggestions> pendingSuggestions;
    @Shadow private boolean windowActive;

    @Shadow protected abstract void show(boolean narrateFirstSuggestion);

    /**
     * Handles suggestions for custom command prefixes
     */
    @Inject(method = "refresh", at = @At("TAIL"))
    private void onRefresh(CallbackInfo ci) {
        String prefix = Leapfrog.COMMAND.getPrefix();
        String text = this.textField.getText();

        if (text.startsWith(prefix) && !text.startsWith("/")) {
            String input = text.substring(prefix.length());
            List<String> suggestions = Leapfrog.COMMAND.getSuggestions(input);

            if (!suggestions.isEmpty()) {
                SuggestionsBuilder builder = new SuggestionsBuilder(text, 0);
                for (String suggestion : suggestions) {
                    builder.suggest(prefix + suggestion);
                }

                this.pendingSuggestions = CompletableFuture.completedFuture(builder.build());
                this.windowActive = true;
                this.show(false);
            }
        }
    }
}