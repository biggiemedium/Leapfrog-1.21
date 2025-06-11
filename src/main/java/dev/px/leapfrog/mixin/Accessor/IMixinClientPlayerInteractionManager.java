package dev.px.leapfrog.mixin.Accessor;

import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientPlayerInteractionManager.class)
public interface IMixinClientPlayerInteractionManager {

    @Accessor("blockBreakingCooldown")
    int getBlockBreakingCooldown();

    @Accessor("blockBreakingCooldown")
    void setBlockBreakingCooldown(int value);

    /**
     * @return
     */
    @Accessor("currentBreakingProgress")
    float getCurrentBreakingProgress();

    /**
     * @param currentBreakingProgress
     */
    @Accessor("currentBreakingProgress")
    void setCurrentBreakingProgress(float currentBreakingProgress);
}
