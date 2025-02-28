package dev.px.leapfrog.Util.Render.NanoVG;

public class Font {
    private final String name;
    private final int handle;

    public Font(String name, int handle) {
        this.name = name;
        this.handle = handle;
    }

    public String getName() {
        return name;
    }

    public int getHandle() {
        return handle;
    }
}