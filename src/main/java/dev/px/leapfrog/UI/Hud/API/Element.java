package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.UI.Containers.ValueHolder;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontRenderer;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;

import java.awt.Color;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author biggiemedium
 * @created 2025-02-22 19:19:16
 */
public abstract class Element extends SettingHolder implements Global {

    private String name, description;
    private Vec2d position, size;
    protected FontRenderer HUDFont = FontUtil.regular24;

    public Element() {
        if(this.getClass().isAnnotationPresent(ElementInterface.class)) {
            this.name = getInterface().name();
            this.description = getInterface().description();
            this.position = new Vec2d(getInterface().x(), getInterface().y());
            this.size = new Vec2d(HUDFont.getStringWidth(description), HUDFont.getFontHeight(description));

        } else {
            throw new RuntimeException("No annotation in " + this.name);
        }
    }

    public ElementInterface getInterface() {
        return this.getClass().getAnnotation(ElementInterface.class);
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface ElementInterface {
        String name();
        String description() default "No Description...";
        double x() default 0;
        double y() default 0;
    }
}