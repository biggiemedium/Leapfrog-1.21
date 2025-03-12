package dev.px.leapfrog.mixin.Input;

import net.minecraft.client.input.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Input.class)
public class MixinInput {
    @Shadow public boolean sneaking;
    @Shadow public boolean jumping;
    @Shadow public float movementSideways;
    @Shadow public float movementForward;
    @Shadow public boolean pressingRight;
    @Shadow public boolean pressingLeft;
    @Shadow public boolean pressingBack;
    @Shadow public boolean pressingForward;
}
