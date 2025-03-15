package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Client.SpotifyManager;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import dev.px.leapfrog.Util.Spotify.Model.Track;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicReference;

@Element.ElementInterface(
        name = "Spotify",
        description = "Displays current Spotify track information",
        x = 5,
        y = 65,
        anchor = Anchor.TOP_LEFT
)
public class SpotifyElement extends Element {

    private final ModeSetting displayMode = new ModeSetting("Mode", this)
            .add(new SubMode("Text"))
            .add(new SubMode("Spotify"))
            .setDefault("Spotify");

    private final BooleanSetting showTitle = new BooleanSetting("Show Title", this, true);
    private final BooleanSetting showArtist = new BooleanSetting("Show Artist", this, true);
    private final BooleanSetting showProgress = new BooleanSetting("Show Progress", this, true);
    private final BooleanSetting showPrefix = new BooleanSetting("Show Prefix", this, true, () -> !displayMode.getValue().getName().equals("Text"));
    private final BooleanSetting showAlbumArt = new BooleanSetting("Show Album Art", this, true, () -> !displayMode.getValue().getName().equals("Spotify"));
    private final NumberSetting maxTitleLength = new NumberSetting("Max Title Length", this, 20, 5, 50, 0, () -> !showTitle.getValue());
    private final NumberSetting maxArtistLength = new NumberSetting("Max Artist Length", this, 15, 5, 30, 0, () -> !showArtist.getValue());
    private final NumberSetting refreshRate = new NumberSetting("Refresh Rate (ms)", this, 1000, 500, 5000, 0);
    private final NumberSetting progressBarHeight = new NumberSetting("Progress Bar Height", this, 4, 1, 5, 1, () -> !displayMode.getValue().getName().equals("Spotify") || !showProgress.getValue());
    private final NumberSetting progressBarRadius = new NumberSetting("Progress Bar Radius", this, 2, 1, 6, 1, () -> !displayMode.getValue().getName().equals("Spotify") || !showProgress.getValue());
    private final ColorSetting progressBarColor = new ColorSetting("Progress Bar Color", this, new Color(26), () -> !displayMode.getValue().getName().equals("Spotify") || !showProgress.getValue());

    private SpotifyManager spotifyManager;
    private long lastUpdate = 0;
    private String cachedDisplayText = "";
    private final AtomicReference<BufferedImage> albumArt = new AtomicReference<>(null);
    private String lastTrackId = "";
    private long lastArtRequest = 0;

    private static final float CORNER_RADIUS = 4.0f;
    private static final float BACKGROUND_PADDING = 4.0f;
    private static final float TEXT_PADDING = 6.0f;
    private static final Color WHITE_COLOR = new Color(255, 255, 255, 255);

    public SpotifyElement() {
        super();
        spotifyManager = Leapfrog.SPOTIFY;

        if (isToggled() && spotifyManager != null && spotifyManager.getAPI().hasTrack()) {
            requestAlbumArt(spotifyManager.getAPI().getTrack());
        }
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (!isToggled()) return;

        updateTrackInfo();

        if (displayMode.getValue().getName().equals("Text")) {
            renderTextMode(matrices);
        } else {
            renderSpotifyMode(matrices);
        }
    }

    private void renderTextMode(MatrixStack matrices) {
        float x = (float) getPosition().x;
        float y = (float) getPosition().y;

        String content = cachedDisplayText;
        float textWidth = HUDFont.getStringWidth(content);
        float textHeight = HUDFont.getFontHeight(content);

        float width = textWidth + (BACKGROUND_PADDING * 2);
        float height = textHeight + (BACKGROUND_PADDING * 2);
        setSize(new Vec2d(width, height));

        RenderUtil.drawHUDElement(matrices, x, y, width, height, CORNER_RADIUS,
                backgroundAlpha.isVisible() ? backgroundAlpha.getValue().intValue() : 200);

        HUDFont.drawString(
                matrices,
                content,
                x + BACKGROUND_PADDING,
                y + BACKGROUND_PADDING,
                WHITE_COLOR.getRGB()
        );
    }

    private void renderSpotifyMode(MatrixStack matrices) {
        float x = (float) getPosition().x;
        float y = (float) getPosition().y;

        Track currentTrack = spotifyManager != null && spotifyManager.getAPI().hasTrack() ?
                spotifyManager.getAPI().getTrack() : null;

        // If no track is playing, just render a simple text message
        if (currentTrack == null) {
            String noTrackMessage = showPrefix.getValue() ? "[Spotify] No track playing" : "No track playing";
            float textWidth = HUDFont.getStringWidth(noTrackMessage);
            float textHeight = HUDFont.getFontHeight(noTrackMessage);

            float width = textWidth + (BACKGROUND_PADDING * 2);
            float height = textHeight + (BACKGROUND_PADDING * 2);
            setSize(new Vec2d(width, height));

            RenderUtil.drawHUDElement(
                    matrices,
                    x, y,
                    width, height,
                    CORNER_RADIUS,
                    backgroundAlpha.isVisible() ? backgroundAlpha.getValue().intValue() : 200
            );

            HUDFont.drawString(
                    matrices,
                    noTrackMessage,
                    x + BACKGROUND_PADDING,
                    y + BACKGROUND_PADDING,
                    WHITE_COLOR.getRGB()
            );
            return;
        }

        // Normal rendering when a track is playing
        BufferedImage art = albumArt.get();
        boolean hasArt = art != null && showAlbumArt.getValue();

        int artSize = 40;
        float totalHeight = Math.max(50, artSize + (BACKGROUND_PADDING * 2));
        float totalWidth = 200;

        float contentX = x + BACKGROUND_PADDING;
        float contentY = y + BACKGROUND_PADDING;

        // Calculate text starting position based on art presence
        float textStartX = contentX;
        if (hasArt) {
            textStartX = contentX + artSize + TEXT_PADDING;
        }

        // Calculate space needed for album art if present
        float albumArtSpace = hasArt ? artSize + TEXT_PADDING : 0;

        // Position progress bar below content
        float progressBarY = y + totalHeight - BACKGROUND_PADDING - progressBarHeight.getValue().floatValue() - 4;

        setSize(new Vec2d(totalWidth, totalHeight));

        RenderUtil.drawHUDElement(
                matrices,
                x, y,
                totalWidth, totalHeight,
                CORNER_RADIUS,
                backgroundAlpha.isVisible() ? backgroundAlpha.getValue().intValue() : 200
        );

        // Render album art if available and enabled
        if (hasArt) {
            RenderUtil.drawImage(matrices, contentX, contentY, art, artSize, artSize);
        }

        float textY = contentY + 2;

        // Render track title
        if (showTitle.getValue()) {
            String title = currentTrack.getName();
            if (title.length() > maxTitleLength.getValue().intValue()) {
                title = title.substring(0, maxTitleLength.getValue().intValue()) + "...";
            }
            HUDFont.drawString(matrices, title, textStartX, textY, WHITE_COLOR.getRGB());
            textY += HUDFont.getFontHeight(title) + 2;
        }

        // Render artist name
        if (showArtist.getValue()) {
            String artist = currentTrack.getArtist();
            if (artist.length() > maxArtistLength.getValue().intValue()) {
                artist = artist.substring(0, maxArtistLength.getValue().intValue()) + "...";
            }
            HUDFont.drawString(matrices, artist, textStartX, textY, WHITE_COLOR.getRGB());
        }

        // Render progress bar
        if (showProgress.getValue() && spotifyManager != null && spotifyManager.getAPI().hasPosition()) {
            int position = spotifyManager.getAPI().getPosition();
            int length = currentTrack.getLength();

            if (length > 0) {
                // Calculate progress bar width to avoid overlap with album art
                float progressBarStartX = x + BACKGROUND_PADDING + albumArtSpace;
                float progressWidth = totalWidth - (BACKGROUND_PADDING * 2) - albumArtSpace;
                float progressFill = (float) position / length * progressWidth;

                // Draw progress bar background
                RenderUtil.drawRoundedRectShader(matrices,
                        progressBarStartX,
                        progressBarY,
                        progressWidth,
                        progressBarHeight.getValue().floatValue(),
                        progressBarRadius.getValue().intValue(),
                        255,
                        new Color(40, 40, 40, 200));

                // Draw progress bar fill
                RenderUtil.drawRoundedRectShader(
                        matrices,
                        progressBarStartX,
                        progressBarY,
                        progressFill,
                        progressBarHeight.getValue().floatValue(),
                        progressBarRadius.getValue().intValue(),
                        255,
                        progressBarColor.getValue()
                );

                String currentTime = formatTime(position);
                String totalTime = formatTime(length);
                float timeY = progressBarY - HUDFont.getFontHeight(currentTime) - 1;

                // Current time (left)
                HUDFont.drawString(
                        matrices,
                        currentTime,
                        progressBarStartX,
                        timeY,
                        WHITE_COLOR.getRGB()
                );

                // Total time (right)
                float totalTimeWidth = HUDFont.getStringWidth(totalTime);
                HUDFont.drawString(
                        matrices,
                        totalTime,
                        progressBarStartX + progressWidth - totalTimeWidth,
                        timeY,
                        WHITE_COLOR.getRGB()
                );
            }
        }
    }

    private void updateTrackInfo() {
        long currentTime = System.currentTimeMillis();

        // Update cached display text and check if art needs to be updated
        if (currentTime - lastUpdate > refreshRate.getValue().intValue()) {
            lastUpdate = currentTime;
            cachedDisplayText = generateDisplayText();

            if (spotifyManager != null && spotifyManager.getAPI().hasTrack()) {
                Track currentTrack = spotifyManager.getAPI().getTrack();
                if (currentTrack != null) {
                    // Check if track changed or we need to request art
                    boolean newTrack = !currentTrack.getId().equals(lastTrackId);
                    boolean artMissing = albumArt.get() == null && showAlbumArt.getValue() &&
                            displayMode.getValue().getName().equals("Spotify");
                    boolean shouldRetryArt = currentTime - lastArtRequest > 30000; // Retry every 30s

                    if (newTrack || (artMissing && shouldRetryArt)) {
                        lastTrackId = currentTrack.getId();
                        if (showAlbumArt.getValue() && displayMode.getValue().getName().equals("Spotify")) {
                            requestAlbumArt(currentTrack);
                        } else {
                            albumArt.set(null);
                        }
                    }
                }
            }
        }
    }

    private String generateDisplayText() {
        if (spotifyManager == null || !spotifyManager.getAPI().isInitialized()) {
            return showPrefix.getValue() ? "[Spotify] Not connected" : "Not connected";
        }

        if (!spotifyManager.getAPI().hasTrack()) {
            return showPrefix.getValue() ? "[Spotify] No track playing" : "No track playing";
        }

        Track currentTrack = spotifyManager.getAPI().getTrack();
        StringBuilder result = new StringBuilder();

        if (showPrefix.getValue()) {
            result.append("[Spotify] ");
        }

        if (showTitle.getValue() && currentTrack != null) {
            String title = currentTrack.getName();
            if (title.length() > maxTitleLength.getValue().intValue()) {
                title = title.substring(0, maxTitleLength.getValue().intValue()) + "...";
            }
            result.append(title);

            if (showArtist.getValue() && currentTrack.getArtist() != null) {
                result.append(" - ");
            }
        }

        if (showArtist.getValue() && currentTrack != null && currentTrack.getArtist() != null) {
            String artist = currentTrack.getArtist();
            if (artist.length() > maxArtistLength.getValue().intValue()) {
                artist = artist.substring(0, maxArtistLength.getValue().intValue()) + "...";
            }
            result.append(artist);
        }

        if (showProgress.getValue() && currentTrack != null && spotifyManager.getAPI().hasPosition()) {
            int position = spotifyManager.getAPI().getPosition();
            int length = currentTrack.getLength();

            if (result.length() > 0) {
                result.append(" ");
            }

            result.append("(").append(formatTime(position)).append("/").append(formatTime(length)).append(")");
        }

        return result.toString();
    }

    private void requestAlbumArt(Track track) {
        if (spotifyManager != null && track != null) {
            try {
                LOGGER.info("Requesting album art for track: " + track.getName());
                lastArtRequest = System.currentTimeMillis();

                // Request album art asynchronously
                spotifyManager.getOpenSpotifyAPI().requestImageAsync(track, image -> {
                    if (image != null) {
                        LOGGER.info("Album art received for: " + track.getName());
                        albumArt.set(image);
                    } else {
                        LOGGER.error("Failed to load album art for: " + track.getName());
                    }
                });
            } catch (Exception e) {
                LOGGER.error("Error requesting album art", e);
            }
        }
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

    @Override
    protected void onEnable() {
        super.onEnable();
        lastTrackId = "";
        albumArt.set(null);

        if (spotifyManager != null && spotifyManager.getAPI().hasTrack() &&
                showAlbumArt.getValue() && displayMode.getValue().getName().equals("Spotify")) {
            requestAlbumArt(spotifyManager.getAPI().getTrack());
        }
    }

    @Override
    protected void onDisable() {
        super.onDisable();
        albumArt.set(null);
    }
}