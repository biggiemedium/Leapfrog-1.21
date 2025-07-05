package dev.px.leapfrog.Util.Render.Font;

import dev.px.leapfrog.Leapfrog;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.io.IOException;
import java.util.Objects;

public class FontUtil {

    public static FontRenderer regular12;
    public static FontRenderer regular14;
    public static FontRenderer regular16;
    public static FontRenderer regular18;
    public static FontRenderer regular20;
    public static FontRenderer regular22;
    public static FontRenderer regular24;

    public static FontRenderer regular_bold12;
    public static FontRenderer regular_bold14;
    public static FontRenderer regular_bold16;
    public static FontRenderer regular_bold18;
    public static FontRenderer regular_bold20;
    public static FontRenderer regular_bold22;
    public static FontRenderer regular_bold24;
    public static FontRenderer regular_bold26;
    public static FontRenderer regular_bold36;
    public static FontRenderer regular_bold46;



    public static @NotNull FontRenderer create(float size, String name) throws IOException, FontFormatException {
        return new FontRenderer(Font.createFont(Font.TRUETYPE_FONT, Objects.requireNonNull(Leapfrog.class.getClassLoader().getResourceAsStream("assets/leapfrog/fonts/" + name + ".ttf"))).deriveFont(Font.PLAIN, size / 2f), size / 2f);
    }

}
