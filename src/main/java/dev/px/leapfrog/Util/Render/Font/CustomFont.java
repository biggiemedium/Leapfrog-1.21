package dev.px.leapfrog.Util.Render.Font;

import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
public class CustomFont {

    private final int handle;
    private final String identifier;
    private final long nvgContext;

    private float cachedAscender;
    private float cachedDescender;
    private float cachedLineHeight;

    public CustomFont(int handle, String identifier, long nvgContext) {
        this.handle = handle;
        this.identifier = identifier;
        this.nvgContext = nvgContext;
        initMetrics();
    }

    private void initMetrics() {
        NanoVG.nvgFontFace(nvgContext, identifier);
        NanoVG.nvgFontSize(nvgContext, 16); // Default size for metrics

        float[] ascender = new float[1];
        float[] descender = new float[1];
        float[] lineHeight = new float[1];

        NanoVG.nvgTextMetrics(nvgContext, ascender, descender, lineHeight);
        this.cachedAscender = ascender[0];
        this.cachedDescender = descender[0];
        this.cachedLineHeight = lineHeight[0];
    }

    public void drawString(String text, float x, float y, float size, int color) {
        NVGColor nvgColor = NVGColor.create();
        float a = ((color >> 24) & 0xff) / 255f;
        float r = ((color >> 16) & 0xff) / 255f;
        float g = ((color >> 8) & 0xff) / 255f;
        float b = (color & 0xff) / 255f;

        NanoVG.nvgFontFace(nvgContext, identifier);
        NanoVG.nvgFontSize(nvgContext, size);
        NanoVG.nvgFillColor(nvgContext, nvgColor.r(r).g(g).b(b).a(a));
        NanoVG.nvgText(nvgContext, x, y, text);
    }

    public void drawCenteredString(String text, float x, float y, float size, int color) {
        float width = getStringWidth(text, size);
        drawString(text, x - width / 2, y, size, color);
    }

    public void drawRightAlignedString(String text, float x, float y, float size, int color) {
        float width = getStringWidth(text, size);
        drawString(text, x - width, y, size, color);
    }

    public void drawStringWithShadow(String text, float x, float y, float size, int color) {
        // Draw shadow
        int shadowColor = (color & 0xFCFCFC) >> 2 | color & 0xFF000000;
        drawString(text, x + 1f, y + 1f, size, shadowColor);
        // Draw main text
        drawString(text, x, y, size, color);
    }

    public void drawCenteredStringWithShadow(String text, float x, float y, float size, int color) {
        float width = getStringWidth(text, size);
        drawStringWithShadow(text, x - width / 2, y, size, color);
    }

    public float getStringWidth(String text, float size) {
        NanoVG.nvgFontFace(nvgContext, identifier);
        NanoVG.nvgFontSize(nvgContext, size);
        float[] bounds = new float[4];
        NanoVG.nvgTextBounds(nvgContext, 0, 0, text, bounds);
        return bounds[2] - bounds[0];
    }

    public float getStringHeight(float size) {
        return (cachedLineHeight * size) / 16f;
    }

    public float getAscender(float size) {
        return (cachedAscender * size) / 16f;
    }

    public float getDescender(float size) {
        return (cachedDescender * size) / 16f;
    }

    public void drawWrappedString(String text, float x, float y, float width, float size, int color) {
        String[] words = text.split(" ");
        float currentX = x;
        float currentY = y;
        float spaceWidth = getStringWidth(" ", size);

        for (String word : words) {
            float wordWidth = getStringWidth(word, size);

            if (currentX + wordWidth > x + width) {
                currentX = x;
                currentY += getStringHeight(size);
            }

            drawString(word, currentX, currentY, size, color);
            currentX += wordWidth + spaceWidth;
        }
    }

    public int getHandle() {
        return handle;
    }

    public String getIdentifier() {
        return identifier;
    }

}
