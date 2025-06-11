package dev.px.leapfrog.mixin.Accessor;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MinecraftClient.class)
public interface IMixinMinecraftClient {

    //@Accessor("loadingContext")
    //MinecraftClient.LoadingContext getLoadingContext();

    /**
     * Gets the current session
     */
    @Accessor("session")
    Session getSession();

    /**
     * Sets the current session (requires @Mutable on the field)
     */
    @Mutable
    @Accessor("session")
    void setSession(Session session);

}
