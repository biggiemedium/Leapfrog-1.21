package dev.px.leapfrog.Manager.Visuals;

import dev.px.leapfrog.Util.Render.Color.AccentColor;

import java.awt.*;
import java.util.ArrayList;

public class ColorManager extends ArrayList<AccentColor> {

    private AccentColor clientColor;

    public ColorManager() {
        this.add(new AccentColor("Froggy", new Color(173, 247, 115), new Color(128, 243, 147)));
        this.add(new AccentColor("Tenacity", new Color(39, 179, 206), new Color(236, 133, 209)));
        this.add(new AccentColor("Opal", new Color(39, 179, 206), new Color(219, 219, 229)));
        this.add(new AccentColor("White", new Color(255, 255, 255), new Color(255, 255, 255)));
        this.add(new AccentColor("ThunderHack", new Color(148, 25, 234), new Color(232, 12, 253)));
        this.add(new AccentColor("Future", new Color(136, 15, 15), new Color(73, 73, 73)));
        this.add(new AccentColor("Dark Blue", new Color(61, 79, 143), new Color(1, 19, 63)));
        this.add(new AccentColor("Pink", new Color(226, 0, 70), new Color(255, 166, 200)));
        this.add(new AccentColor("Sunset", new Color(253, 145, 21), new Color(245, 106, 230)));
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

    public AccentColor getAccentColorByClass(Class<AccentColor> modClass) {
        return this.stream()
                .filter(color -> color.getClass().equals(modClass))
                .findFirst()
                .orElse(null);
    }

    public ArrayList<AccentColor> getColors() {
        return this;
    }
}