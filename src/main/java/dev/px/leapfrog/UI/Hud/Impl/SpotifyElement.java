package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;
import dev.px.leapfrog.Util.Spotify.Model.Track;
import dev.px.leapfrog.Util.Spotify.SpotifyAPI;
import dev.px.leapfrog.Manager.Client.SpotifyManager;
import net.minecraft.client.util.math.MatrixStack;

@Element.ElementInterface(name = "Spotify", description = "Shows current playing song", x = 50, y = 20)
public class SpotifyElement extends TextElement {

    private BooleanSetting showPrefix = new BooleanSetting("Show Prefix", this, false);
    private BooleanSetting track = new BooleanSetting("Track", this, true);
    private NumberSetting trackCharLimit = new NumberSetting("Track Char Limit", this, 25, 5, 60, 0,
            () -> !track.getValue());
    private BooleanSetting artist = new BooleanSetting("Artist", this, true);
    private NumberSetting artistCharLimit = new NumberSetting("Artist Char Limit", this, 20, 5, 100, 0,
            () -> !artist.getValue());
    private BooleanSetting time = new BooleanSetting("Time", this, true); // i.e (1:05/3:00)

    @Override
    protected String getText() {
        if (! Leapfrog. SPOTIFY. getAPI().isInitialized() || !Leapfrog. SPOTIFY.getAPI().hasTrack()) {
            return "No song playing";
        }

        SpotifyAPI api = Leapfrog. SPOTIFY.getAPI();
        Track currentTrack = api.getTrack();

        if(! api.isConnected()) {
            return "No Connection... ";
        }

        if (currentTrack == null || ! api.hasTrack()) {
            return "No song playing";
        }

        StringBuilder text = new StringBuilder();

        if(this.showPrefix. getValue()) {
            text.append("[SPOTIFY] ");
        }

        // Add track name if enabled
        if (track.getValue()) {
            String trackName = currentTrack.getName();
            text.append(truncateText(trackName, this.trackCharLimit.getValue().intValue()));
        }

        // Add artist if enabled
        if (artist.getValue()) {
            if (text.length() > 0 && track.getValue()) {
                text. append(" - ");
            }
            String artistName = currentTrack.getArtist();
            text.append(truncateText(artistName, this.artistCharLimit.getValue().intValue()));
        }

        // Add time if enabled AND position is available
        if (time.getValue() && api.hasPosition()) {
            if (text.length() > 0) {
                text.append(" ");
            }
            try {
                int currentPosition = api.getPosition();
                int totalLength = currentTrack.getLength();
                text.append("(")
                        .append(formatTime(currentPosition))
                        .append("/")
                        .append(formatTime(totalLength))
                        .append(")");
            } catch (IllegalStateException e) {
                // Position not available yet, skip showing time
            }
        }

        // Return "No song playing" if all settings are disabled
        if (text.length() == 0) {
            return "No song playing";
        }

        return text. toString();
    }

    /**
     * Formats milliseconds into MM:SS format
     */
    private String formatTime(int milliseconds) {
        int seconds = milliseconds / 1000;
        int minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    /**
     * Truncates text to specified length and adds "..." if truncated
     */
    private String truncateText(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, Math.max(0, maxLength - 3)) + "...";
    }
}