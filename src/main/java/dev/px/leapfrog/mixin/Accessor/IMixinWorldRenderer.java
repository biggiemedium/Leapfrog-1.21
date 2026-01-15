package dev.px.leapfrog.mixin.Accessor;

import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.player.BlockBreakingInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WorldRenderer.class)
public interface IMixinWorldRenderer {

    /**
     * Gets the map of all block breaking infos in the world
     * @return Map of block breaking information
     */
    @Accessor("blockBreakingInfos")
    Int2ObjectMap<BlockBreakingInfo> getBlockBreakingInfos();

    /**
     * @return
     */
    @Accessor("frustum")
    Frustum getFrustum();
}
