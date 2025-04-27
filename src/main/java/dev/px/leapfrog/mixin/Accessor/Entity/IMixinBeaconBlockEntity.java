package dev.px.leapfrog.mixin.Accessor.Entity;

import net.minecraft.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BeaconBlockEntity.class)
public interface IMixinBeaconBlockEntity {
    @Accessor("level")
    int getBeaconLevel();
}
