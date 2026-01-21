package dev.px.leapfrog.Manager.Visuals;

import dev.px.leapfrog.Util.Render.Color.AccentColor;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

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
        this.add(new AccentColor("Neon Dreams", new Color(255, 0, 153), new Color(73, 50, 255)));
        this.add(new AccentColor("Dark Blue", new Color(61, 79, 143), new Color(1, 19, 63)));
        this.add(new AccentColor("Lime", new Color(18, 255, 247), new Color(179, 255, 171)));
        this.add(new AccentColor("Future", new Color(136, 15, 15), new Color(73, 73, 73)));
        this.add(new AccentColor("Orange Juice", new Color(252, 74, 26), new Color(247, 183, 51)));
        this.add(new AccentColor("Watermelon", new Color(236, 68, 155), new Color(153, 244, 67)));
        this.add(new AccentColor("Amethyst", new Color(144, 99, 205), new Color(98, 67, 140)));
        this.add(new AccentColor("Purple Fire", new Color(104, 71, 141), new Color(177, 162, 202)));
        this.add(new AccentColor("Pastel", new Color(255, 109, 106), new Color(191, 82, 80)));
        this.add(new AccentColor("Tropical Ice", new Color(102, 255, 209), new Color(6, 149, 255)));
        this.add(new AccentColor("Magenta", new Color(213, 63, 119), new Color(157, 68, 110)));
        this.add(new AccentColor("Lavender", new Color(219, 166, 247), new Color(152, 115, 172)));
        this.add(new AccentColor("Spearmint", new Color(97, 194, 162), new Color(65, 130, 108)));
        this.add(new AccentColor("Jade Green", new Color(0, 168, 107), new Color(0, 105, 66)));
        this.add(new AccentColor("ThunderHack", new Color(101, 1, 171), new Color(206, 91, 220)));

        // New themes
        this.add(new AccentColor("Cherry Blossom", new Color(255, 183, 197), new Color(255, 123, 137)));
        this.add(new AccentColor("Midnight", new Color(45, 52, 54), new Color(19, 15, 64)));
        this.add(new AccentColor("Golden Hour", new Color(250, 208, 44), new Color(255, 141, 0)));
        this.add(new AccentColor("Arctic", new Color(214, 234, 248), new Color(155, 193, 228)));
        this.add(new AccentColor("Ruby", new Color(224, 17, 95), new Color(165, 0, 52)));
        this.add(new AccentColor("Deep Sea", new Color(0, 119, 182), new Color(3, 4, 94)));
        this.add(new AccentColor("Cosmic", new Color(71, 23, 246), new Color(179, 18, 246)));
        this.add(new AccentColor("Volcano", new Color(252, 70, 107), new Color(63, 94, 251)));
        this.add(new AccentColor("Northern Lights", new Color(4, 225, 148), new Color(128, 64, 252)));
        this.add(new AccentColor("Cotton Candy", new Color(255, 182, 193), new Color(173, 216, 230)));

        // New themes added
        //this.add(new AccentColor("Forest", new Color(34, 139, 34), new Color(0, 100, 0)));
        //this.add(new AccentColor("Desert Sand", new Color(237, 201, 175), new Color(189, 154, 130)));
        //this.add(new AccentColor("Emerald Dream", new Color(0, 230, 118), new Color(0, 148, 50)));
        //this.add(new AccentColor("Cyber Punk", new Color(250, 5, 123), new Color(17, 248, 255)));
        //this.add(new AccentColor("Royal Gold", new Color(255, 215, 0), new Color(184, 134, 11)));
        //this.add(new AccentColor("Blood Moon", new Color(178, 31, 31), new Color(253, 187, 45)));
        //this.add(new AccentColor("Electric Violet", new Color(148, 0, 211), new Color(75, 0, 130)));
        //this.add(new AccentColor("Ocean Storm", new Color(0, 180, 216), new Color(72, 149, 239)));
        //this.add(new AccentColor("Molten Core", new Color(255, 69, 0), new Color(255, 140, 0)));
        //this.add(new AccentColor("Matrix", new Color(0, 255, 0), new Color(0, 100, 0)));
        //this.add(new AccentColor("Nebula", new Color(203, 45, 246), new Color(12, 56, 241)));
        //this.add(new AccentColor("Solar Flare", new Color(255, 69, 0), new Color(255, 215, 0)));
        //this.add(new AccentColor("Frozen", new Color(161, 196, 253), new Color(194, 233, 251)));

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


    /**
     * Get recommended themes based on color similarity (optimized with arrays)
     * @param base The base theme to find similar themes for
     * @return Array of up to 3 recommended themes (never null)
     */
    public AccentColor[] getRecommendationsBasedOff(AccentColor base) {
        AccentColor[] top3 = new AccentColor[3];
        double[] scores = new double[3];
        scores[0] = scores[1] = scores[2] = -1;

        int size = this.size();
        for (int i = 0; i < size; i++) {
            AccentColor other = this.get(i);
            if (other == base) continue;

            double score = similarity(base, other);

            // Insert into top 3 if score is high enough
            if (score > scores[0]) {
                scores[2] = scores[1]; top3[2] = top3[1];
                scores[1] = scores[0]; top3[1] = top3[0];
                scores[0] = score; top3[0] = other;
            } else if (score > scores[1]) {
                scores[2] = scores[1]; top3[2] = top3[1];
                scores[1] = score; top3[1] = other;
            } else if (score > scores[2]) {
                scores[2] = score; top3[2] = other;
            }
        }

        return top3;
    }

    /**
     * Calculate similarity between two accent colors
     * Higher score = more similar
     */
    private double similarity(AccentColor a, AccentColor b) {
        Color a1 = a.getMainColor();
        Color a2 = a.getAlternativeColor();
        Color b1 = b.getMainColor();
        Color b2 = b.getAlternativeColor();

        double d = distSq(a1, b1) + distSq(a2, b2);

        // Higher = more similar
        return 1.0 / (1.0 + d);
    }

    /**
     * Calculate squared distance between two colors in RGB space
     */
    private double distSq(Color c1, Color c2) {
        double dr = c1.getRed() - c2.getRed();
        double dg = c1.getGreen() - c2.getGreen();
        double db = c1.getBlue() - c2.getBlue();
        return dr * dr + dg * dg + db * db;
    }
}