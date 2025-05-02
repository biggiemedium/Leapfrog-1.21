package dev.px.leapfrog.Util.Interfaces;

import net.minecraft.entity.LivingEntity;

import javax.annotation.Nullable;

public interface TargetProvider {

    @Nullable
    LivingEntity getTarget(); // returns the current target, or null if none

}
