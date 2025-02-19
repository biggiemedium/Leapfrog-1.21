package dev.px.leapfrog.UI.Hud;

import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.Util.ADT.Pair;
import dev.px.leapfrog.Util.Interfaces.Toggleable;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public abstract class Element implements Toggleable {


    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface ElementInterface {
        String name();
        float x() default 0f;
        float y() default 0f;
        float width() default 100f;
        float height() default 20f;
        LayoutType layout() default LayoutType.FLOW;
        Anchor anchor() default Anchor.TOP_LEFT;
        boolean resizable() default true;
    }
}
