package dev.px.leapfrog.Util.Render.Color;

import java.awt.*;

public class AccentColor {

    private String name;
    private Color mainColor;
    private Color alternativeColor;

    public AccentColor(String name, Color mainColor, Color alternativeColor) {
        this.name = name;
        this.mainColor = mainColor;
        this.alternativeColor = alternativeColor;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Color getMainColor() {
        return mainColor;
    }

    public void setMainColor(Color mainColor) {
        this.mainColor = mainColor;
    }

    public Color getAlternativeColor() {
        return alternativeColor;
    }

    public void setAlternativeColor(Color alternativeColor) {
        this.alternativeColor = alternativeColor;
    }

}
