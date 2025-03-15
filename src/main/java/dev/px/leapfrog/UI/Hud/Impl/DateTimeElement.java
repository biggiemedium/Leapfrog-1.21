package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Element.ElementInterface(name = "DateTime", x = 5, y = 25, anchor = Anchor.TOP_LEFT)
public class DateTimeElement extends TextElement {

    private final BooleanSetting showYear = new BooleanSetting("Show Year", this, true);
    private final BooleanSetting showMonth = new BooleanSetting("Show Month", this, true);
    private final BooleanSetting showDay = new BooleanSetting("Show Day", this, true);
    private final BooleanSetting showHour = new BooleanSetting("Show Hour", this, true);
    private final BooleanSetting showMinute = new BooleanSetting("Show Minute", this, true);
    private final BooleanSetting showSecond = new BooleanSetting("Show Second", this, true);
    private final BooleanSetting use12HourFormat = new BooleanSetting("12-Hour Format", this, false);

    public DateTimeElement() {
        super();
    }

    @Override
    protected String getText() {
        LocalDateTime now = LocalDateTime.now();
        StringBuilder result = new StringBuilder();

        // Date components
        if (showYear.getValue() || showMonth.getValue() || showDay.getValue()) {
            List<String> dateComponents = new ArrayList<>();

            if (showYear.getValue()) {
                dateComponents.add(String.format("%04d", now.getYear()));
            }
            if (showMonth.getValue()) {
                dateComponents.add(String.format("%02d", now.getMonthValue()));
            }
            if (showDay.getValue()) {
                dateComponents.add(String.format("%02d", now.getDayOfMonth()));
            }

            result.append(String.join("-", dateComponents));
        }

        // Time components
        if (showHour.getValue() || showMinute.getValue() || showSecond.getValue()) {
            if (result.length() > 0) {
                result.append(" "); // Add space between date and time
            }

            List<String> timeComponents = new ArrayList<>();
            int hour = now.getHour();
            String amPm = "";

            // Handle 12-hour format conversion
            if (use12HourFormat.getValue()) {
                if (hour == 0) {
                    hour = 12;
                    amPm = " AM";
                } else if (hour == 12) {
                    amPm = " PM";
                } else if (hour > 12) {
                    hour -= 12;
                    amPm = " PM";
                } else {
                    amPm = " AM";
                }
            }

            if (showHour.getValue()) {
                timeComponents.add(String.format("%02d", hour));
            }
            if (showMinute.getValue()) {
                timeComponents.add(String.format("%02d", now.getMinute()));
            }
            if (showSecond.getValue()) {
                timeComponents.add(String.format("%02d", now.getSecond()));
            }

            result.append(String.join(":", timeComponents)).append(amPm);
        }

        return result.length() > 0 ? result.toString() : "No components selected";
    }
}