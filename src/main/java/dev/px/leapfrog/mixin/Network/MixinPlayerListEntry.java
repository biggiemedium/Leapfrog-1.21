package dev.px.leapfrog.mixin.Network;

import com.mojang.authlib.GameProfile;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Game.Entity.CapeUser;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListEntry.class)
public class MixinPlayerListEntry {

    @Unique
    private boolean hasCapeLoaded;

    @Unique
    private Identifier customCapeTexture;

    @Inject(method = "<init>(Lcom/mojang/authlib/GameProfile;Z)V", at = @At("TAIL"))
    private void innitMouth(GameProfile profile, boolean secureChatEnforced, CallbackInfo ci) {
        daTexture(profile);
    }

    @Inject(method = "getSkinTextures", at = @At("TAIL"), cancellable = true)
    public void setCapeTexture(CallbackInfoReturnable<SkinTextures> cir) {
        if (customCapeTexture != null) {
            SkinTextures prev = cir.getReturnValue();
            SkinTextures newTextures = new SkinTextures(prev.texture(), prev.textureUrl(), customCapeTexture, customCapeTexture, prev.model(), prev.secure());
            cir.setReturnValue(newTextures);
        }
    }

    private void daTexture(GameProfile profile) {
        if (hasCapeLoaded) return;
        hasCapeLoaded = true;

        String playerName = profile.getName();
        CapeUser capeUser = Leapfrog.CAPE.findCapeUser(playerName);

        if (capeUser != null) {
            switch (capeUser.getStatus()) {
                case User -> customCapeTexture = Identifier.of("leapfrog", "capes/usercape.png");
                case Developer -> customCapeTexture = Identifier.of("leapfrog", "capes/devcape.png");
            }
        }
    }
}