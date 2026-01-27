package dev.px.leapfrog.mixin.Render;

import dev.px.leapfrog.Event.Game.TickCounterEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderTickCounter.Dynamic.class)
public class MixinRenderTickCounter {


    @Shadow private float lastFrameDuration;

    @Shadow private long prevTimeMillis;

    @Shadow @Final private float tickTime;

    @Shadow private float tickDelta;

    /**
     * @author Shoreline
     *
     * @param timeMillis
     * @param cir
     */
    @Inject(method = "beginRenderTick(J)I", at = @At(value = "HEAD"), cancellable = true)
    private void hookBeginRenderTick(long timeMillis, CallbackInfoReturnable<Integer> cir) {
        TickCounterEvent tickCounterEvent = new TickCounterEvent();
        Leapfrog.EVENT_BUS.register(tickCounterEvent);
        if (tickCounterEvent.isCancelled()) {
            lastFrameDuration = ((timeMillis - prevTimeMillis) / tickTime) * tickCounterEvent.getTicks();
            prevTimeMillis = timeMillis;
            tickDelta += lastFrameDuration;
            int i = (int) tickDelta;
            tickDelta -= i;
            cir.setReturnValue(i);
        }
    }
}
