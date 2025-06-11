package dev.px.leapfrog.mixin.Accessor.GUI;

import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Screen.class)
public interface IMixinScreen {

    /**
     * Accessor for the protected addDrawableChild method in Screen class
     * @param drawableElement The element to add to the screen
     * @return The added element
     * @param <T> Type that extends Element, Drawable, and Selectable
     */
    @Invoker("addDrawableChild")
    <T extends Element & Drawable & Selectable> T invokeAddDrawableChild(T drawableElement);

}
