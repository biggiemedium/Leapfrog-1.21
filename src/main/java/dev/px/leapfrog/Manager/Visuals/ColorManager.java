package dev.px.leapfrog.Manager.Visuals;

import dev.px.leapfrog.Util.Render.Color.AccentColor;

import java.awt.*;
import java.util.ArrayList;

public class ColorManager extends ArrayList<AccentColor> {

    private AccentColor clientColor;

    public ColorManager() {
        this.add(new AccentColor("Froggy", new Color(179, 248, 129), new Color(91, 225, 115)));
        this.add(new AccentColor("Tenacity", new Color(39, 179, 206), new Color(236, 133, 209)));
        this.add(new AccentColor("Opal", new Color(39, 179, 206), new Color(219, 219, 229)));
        this.add(new AccentColor("Sunset", new Color(253, 145, 21), new Color(245, 106, 230)));
        this.add(new AccentColor("Pink", new Color(226, 0, 70), new Color(255, 166, 200)));
        this.add(new AccentColor("Titanium", new Color(133, 147, 152), new Color(40, 48, 72)));
        this.add(new AccentColor("Blaster", new Color(255, 172, 94), new Color(199, 121, 208)));
        this.add(new AccentColor("Blossom", new Color(226, 208, 249), new Color(49, 119, 115)));
        this.add(new AccentColor("White", new Color(255, 255, 255), new Color(255, 255, 255)));
        this.add(new AccentColor("ThunderHack", new Color(101, 1, 171), new Color(206, 91, 220)));
        this.add(new AccentColor("Dark Blue", new Color(61, 79, 143), new Color(1, 19, 63)));
        this.add(new AccentColor("Lime", new Color(18, 255, 247), new Color(179, 255, 171)));
        this.add(new AccentColor("Future", new Color(136, 15, 15), new Color(73, 73, 73)));
        this.add(new AccentColor("Orange Juice", new Color(252, 74, 26), new Color(247, 183, 51)));
        this.add(new AccentColor("Watermelon", new Color(236, 68, 155), new Color(153, 244, 67)));

        clientColor = this.getFirst();
    }

    public AccentColor getClientColor() {
        return clientColor;
    }

    public void setClientColor(AccentColor clientColor) {
        this.clientColor = clientColor;
    }

    public AccentColor getAccentColorByName(String name) {
        return this.stream()
                .filter(color -> color.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public ArrayList<AccentColor> getColors() {
        return this;
    }
}