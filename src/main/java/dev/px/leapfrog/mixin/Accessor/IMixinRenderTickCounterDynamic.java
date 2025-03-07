package dev.px.leapfrog.mixin.Accessor;

import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderTickCounter.Dynamic.class)
public interface IMixinRenderTickCounterDynamic {

    @Accessor("lastFrameDuration")
    void setLastFrameDuration(float value);

    @Accessor("lastFrameDuration")
    float getLastFrameDuration();

}
