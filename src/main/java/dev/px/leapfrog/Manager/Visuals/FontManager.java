package dev.px.leapfrog.Manager.Visuals;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Font.CustomFont;
import dev.px.leapfrog.Util.Render.Font.FontRenderer;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryUtil;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.HashMap;

public class FontManager implements Global {

    public FontManager() {
        try {
            FontUtil.regular18 = FontUtil.create(18, "regular");
            FontUtil.regular20 = FontUtil.create(20, "regular");
            FontUtil.regular22 = FontUtil.create(22, "regular");
            FontUtil.regular24 = FontUtil.create(24, "regular");
            FontUtil.regular16 = FontUtil.create(16, "regular");
            FontUtil.regular14 = FontUtil.create(14, "regular");
            FontUtil.regular12 = FontUtil.create(12, "regular");

            FontUtil.regular_bold18 = FontUtil.create(18, "regular_bold");
            FontUtil.regular_bold20 = FontUtil.create(20, "regular_bold");
            FontUtil.regular_bold22 = FontUtil.create(22, "regular_bold");
            FontUtil.regular_bold24 = FontUtil.create(24, "regular_bold");
            FontUtil.regular_bold16 = FontUtil.create(16, "regular_bold");
            FontUtil.regular_bold14 = FontUtil.create(14, "regular_bold");
            FontUtil.regular_bold12 = FontUtil.create(12, "regular_bold");
            FontUtil.regular_bold26 = FontUtil.create(26, "regular_bold");

        } catch (IOException | FontFormatException e) {
            throw new RuntimeException(e);
        }
    }


}
