package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.StringSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;

import java.util.Calendar;

/**
 * HUD Element that displays time-based greetings with the player's name
 * @author biggiemediumDon
 * @since 2025-03-13
 */
@Element.ElementInterface(
        name = "Greeting",
        description = "Displays personalized greetings",
        x = 5,
        y = 45,
        anchor = Anchor.TOP_LEFT
)
public class GreetingElement extends TextElement {

    private final BooleanSetting showPlayerName = new BooleanSetting("Show Name", this, true);
    private final ModeSetting greetingStyle = new ModeSetting("Style", this)
            .add(new SubMode("Casual"))
            .add(new SubMode("Formal"))
            .add(new SubMode("Simple"))
            .add(new SubMode("Custom"))
            .setDefault("Casual");

    private final BooleanSetting useTimeOfDay = new BooleanSetting("Time-Based", this, true,
            () -> !greetingStyle.getValue().getName().equals("Formal"));
    private final StringSetting customGreeting = new StringSetting("Custom Text", this, "Hello,",
            () -> !greetingStyle.getValue().getName().equals("Custom"));

    /**
     * Creates a new greeting element with customizable message styles
     */
    public GreetingElement() {
        super();
    }

    @Override
    protected String getText() {
        if (mc.player == null) return "Welcome!";

        String playerName = showPlayerName.getValue() ? " " + mc.player.getName().getString() : "";
        String greeting = getGreeting();

        return greeting + playerName;
    }

    /**
     * Determines the appropriate greeting based on settings and time of day
     * @return The greeting text without player name
     */
    private String getGreeting() {
        SubMode style = (SubMode) greetingStyle.getValue();

        /* Return custom greeting if that mode is selected */
        if (style.getName().equals("Custom")) {
            return customGreeting.getValue();
        }

        /* If time-based is disabled, return generic greeting based on style */
        if (!useTimeOfDay.getValue()) {
            switch (style.getName()) {
                case "Casual":
                    return "Hey,";
                case "Formal":
                    return "Welcome,";
                case "Simple":
                default:
                    return "Hi,";
            }
        }

        /* Get current hour to determine greeting based on time of day */
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        /* Morning: 5:00 AM - 11:59 AM
           Afternoon: 12:00 PM - 5:59 PM
           Evening: 6:00 PM - 9:59 PM
           Night: 10:00 PM - 4:59 AM */

        if (hour >= 5 && hour < 12) {
            /* Morning greetings */
            switch (style.getName()) {
                case "Casual":
                    return "Morning,";
                case "Formal":
                    return "Good morning,";
                case "Simple":
                default:
                    return "Hi,";
            }
        } else if (hour >= 12 && hour < 18) {
            /* Afternoon greetings */
            switch (style.getName()) {
                case "Casual":
                    return "Hey,";
                case "Formal":
                    return "Good afternoon,";
                case "Simple":
                default:
                    return "Hi,";
            }
        } else if (hour >= 18 && hour < 22) {
            /* Evening greetings */
            switch (style.getName()) {
                case "Casual":
                    return "Evening,";
                case "Formal":
                    return "Good evening,";
                case "Simple":
                default:
                    return "Hi,";
            }
        } else {
            /* Night greetings */
            switch (style.getName()) {
                case "Casual":
                    return "Night,";
                case "Formal":
                    return "Good night,";
                case "Simple":
                default:
                    return "Hi,";
            }
        }
    }
}