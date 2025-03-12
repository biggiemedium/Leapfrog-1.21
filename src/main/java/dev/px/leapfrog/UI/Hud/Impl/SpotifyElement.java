package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.RenderUtil;
import dev.px.leapfrog.Util.Spotify.Model.Track;
import dev.px.leapfrog.Manager.Client.SpotifyManager;
import dev.px.leapfrog.Util.Spotify.Open.Model.Track.Image;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Element.ElementInterface(name = "Spotify", description = "Display Spotify playback information", x = 5, y = 80, anchor = Anchor.TOP_RIGHT)
public class SpotifyElement extends Element {

    private final ModeSetting displayMode = new ModeSetting("Mode", this)
            .add(new SubMode("Spotify"))
            .add(new SubMode("Text"))
            .setDefault("Spotify");

    /**
     * Spotify mode settings
     */
    private final NumberSetting cornerRadius = new NumberSetting("Corner Radius", this, 4, 0, 10, 0.5f,
            () -> displayMode.getValue().getName().equalsIgnoreCase("Spotify"));
    private final ColorSetting backgroundColor = new ColorSetting("Background Color", this, new Color(30, 30, 30, 200),
            () -> displayMode.getValue().getName().equalsIgnoreCase("Spotify"));
    private final BooleanSetting showArtwork = new BooleanSetting("Show Artwork", this, true,
            () -> displayMode.getValue().getName().equalsIgnoreCase("Spotify"));
    private final NumberSetting artSize = new NumberSetting("Artwork Size", this, 40, 20, 80, 1,
            () -> showArtwork.getValue() && displayMode.getValue().getName().equalsIgnoreCase("Spotify"));

    /**
     * Text mode settings
     */
    private final BooleanSetting showTrackName = new BooleanSetting("Show Track Name", this, true,
            () -> displayMode.getValue().getName().equalsIgnoreCase("Text"));
    private final BooleanSetting showArtist = new BooleanSetting("Show Artist", this, true,
            () -> displayMode.getValue().getName().equalsIgnoreCase("Text"));
    private final BooleanSetting showTimeInText = new BooleanSetting("Show Time", this, true,
            () -> displayMode.getValue().getName().equalsIgnoreCase("Text"));

    /**
     * Common settings
     */
    private final BooleanSetting showProgress = new BooleanSetting("Show Progress", this, true);
    private final ColorSetting accentColor = new ColorSetting("Accent Color", this, Color.WHITE);
    private final NumberSetting progressThickness = new NumberSetting("Progress Thickness", this, 2, 1, 5, 0.5f,
            () -> showProgress.getValue());

    /**
     * Text mode constants
     */
    private static final float TEXT_BACKGROUND_PADDING = 1.5f;
    private static final float TEXT_CORNER_RADIUS = 2.0f;
    private static final float TEXT_Y_OFFSET = 2.0f;
    private static final Color TEXT_COLOR = Color.WHITE;

    /**
     * Spotify mode constants
     */
    private static final int PADDING = 5;
    private static final int MIN_WIDTH = 150;
    private static final float ARC_RADIUS = 16f;
    private static final float PROGRESS_CIRCLE_PADDING = 15f;

    /**
     * Animations
     */
    private final Animation playingAnimation = new Animation(300f, false, Easing.CUBIC_OUT);

    /**
     * Spotify data
     */
    private Track currentTrack;
    private Identifier albumArtTexture;
    private final Map<String, Identifier> albumArtCache = new HashMap<>();
    private boolean loadingAlbumArt = false;

    /**
     * State tracking
     */
    private long lastUpdateTime = 0;
    private long lastPositionUpdateTime = 0;
    private int currentPosition = 0;
    private int lastKnownPosition = 0;
    private boolean isPlaying = false;

    /**
     * Update intervals and counters
     */
    private static final int UPDATE_INTERVAL = 500;
    private static final int POSITION_UPDATE_INTERVAL = 1000;
    private int positionUpdateFailCount = 0;

    public SpotifyElement() {
        super();
        updateSize();
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        updateSpotifyData();

        if (displayMode.getValue().getName().equalsIgnoreCase("Text")) {
            renderTextMode(matrices);
        } else {
            renderSpotifyMode(matrices);
        }
    }

    /**
     * Updates Spotify track data from the API
     */
    private void updateSpotifyData() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime <= UPDATE_INTERVAL) {
            updatePositionEstimate(currentTime);
            return;
        }

        lastUpdateTime = currentTime;
        SpotifyManager spotifyManager = Leapfrog.SPOTIFY;
        if (spotifyManager == null || spotifyManager.getAPI() == null) {
            currentTrack = null;
            isPlaying = false;
            return;
        }

        try {
            if (spotifyManager.getAPI().hasTrack()) {
                Track newTrack = spotifyManager.getAPI().getTrack();

                if (newTrack != null) {
                    boolean trackChanged = currentTrack == null ||
                            !currentTrack.getId().equals(newTrack.getId());

                    if (trackChanged) {
                        currentTrack = newTrack;
                        if (displayMode.getValue().getName().equalsIgnoreCase("Spotify") &&
                                showArtwork.getValue()) {
                            albumArtTexture = null;
                            loadAlbumArt(currentTrack.getId(), spotifyManager);
                        }
                    } else if (currentTrack != null && showArtwork.getValue() && albumArtTexture == null) {
                        if (albumArtCache.containsKey(currentTrack.getId())) {
                            albumArtTexture = albumArtCache.get(currentTrack.getId());
                        } else {
                            loadAlbumArt(currentTrack.getId(), spotifyManager);
                        }
                    }

                    isPlaying = spotifyManager.getAPI().isPlaying();
                    playingAnimation.setState(isPlaying);

                    updateTrackPosition(currentTime, spotifyManager);
                }
            } else {
                currentTrack = null;
                isPlaying = false;
                currentPosition = 0;
                lastKnownPosition = 0;
            }
        } catch (Exception e) {
            if (!(e instanceof IllegalStateException && e.getMessage() != null &&
                    e.getMessage().contains("Position is not known"))) {
                LOGGER.error("Error updating Spotify data: " + e.getMessage());
            }
        }

        updateSize();
    }

    /**
     * Estimates the current position between API updates
     */
    private void updatePositionEstimate(long currentTime) {
        if (isPlaying && lastPositionUpdateTime > 0) {
            long timeSinceLastUpdate = currentTime - lastPositionUpdateTime;
            if (timeSinceLastUpdate < 5000) {
                currentPosition = lastKnownPosition + (int) timeSinceLastUpdate;
            }
        }
    }

    /**
     * Updates the track position using the API
     */
    private void updateTrackPosition(long currentTime, SpotifyManager spotifyManager) {
        if (currentTime - lastPositionUpdateTime < POSITION_UPDATE_INTERVAL) {
            return;
        }

        try {
            int newPosition = spotifyManager.getAPI().getPosition();
            currentPosition = newPosition;
            lastKnownPosition = newPosition;
            lastPositionUpdateTime = currentTime;
            positionUpdateFailCount = 0;
        } catch (IllegalStateException e) {
            positionUpdateFailCount++;

            if (isPlaying && currentTrack != null && positionUpdateFailCount < 10) {
                if (lastPositionUpdateTime > 0) {
                    long timeSinceLastUpdate = currentTime - lastPositionUpdateTime;
                    currentPosition = lastKnownPosition + (int) timeSinceLastUpdate;
                }
            }
        }
    }

    /**
     * Loads album art for the given track ID
     */
    private void loadAlbumArt(String trackId, SpotifyManager spotifyManager) {
        if (loadingAlbumArt || trackId == null || trackId.isEmpty() ||
                spotifyManager == null || spotifyManager.getOpenSpotifyAPI() == null) {
            return;
        }

        if (albumArtCache.containsKey(trackId)) {
            albumArtTexture = albumArtCache.get(trackId);
            return;
        }

        loadingAlbumArt = true;
        LOGGER.info("Loading album art for track: " + trackId);

        CompletableFuture.runAsync(() -> {
            try {
                spotifyManager.getOpenSpotifyAPI().requestOpenTrackAsync(trackId, openTrack -> {
                    if (openTrack == null || openTrack.album == null ||
                            openTrack.album.images == null || openTrack.album.images.isEmpty()) {
                        LOGGER.error("No album images found for track: " + trackId);
                        loadingAlbumArt = false;
                        return;
                    }

                    String imageUrl = null;
                    for (Image img : openTrack.album.images) {
                        if (img != null && img.url != null && img.width != null && img.width <= 300) {
                            imageUrl = img.url;
                            break;
                        }
                    }

                    if (imageUrl == null && !openTrack.album.images.isEmpty() &&
                            openTrack.album.images.get(0) != null) {
                        imageUrl = openTrack.album.images.get(0).url;
                    }

                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        final String finalImageUrl = imageUrl;
                        LOGGER.info("Found album art URL: " + finalImageUrl);
                        CompletableFuture.runAsync(() -> loadImageTexture(finalImageUrl, trackId));
                    } else {
                        LOGGER.error("No valid image URL found for track: " + trackId);
                        loadingAlbumArt = false;
                    }
                });
            } catch (Exception e) {
                LOGGER.error("Error loading album art: " + e.getMessage());
                loadingAlbumArt = false;
            }
        });
    }

    /**
     * Loads an image from a URL and creates a texture
     */
    private void loadImageTexture(String imageUrl, String trackId) {
        try {
            LOGGER.info("Loading image from URL: " + imageUrl);
            HttpURLConnection connection = (HttpURLConnection) new URL(imageUrl).openConnection();
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.connect();

            if (connection.getResponseCode() != 200) {
                LOGGER.error("Failed to load image, HTTP code: " + connection.getResponseCode());
                loadingAlbumArt = false;
                return;
            }

            try (InputStream in = connection.getInputStream()) {
                LOGGER.info("Reading image data...");
                NativeImage image = NativeImage.read(in);
                if (image != null) {
                    NativeImageBackedTexture texture = new NativeImageBackedTexture(image);
                    Identifier textureId = Identifier.of("leapfrog", "spotify/album_" + trackId);

                    if (mc != null) {
                        mc.execute(() -> {
                            try {
                                LOGGER.info("Registering texture: " + textureId);
                                mc.getTextureManager().registerTexture(textureId, texture);
                                albumArtCache.put(trackId, textureId);
                                if (currentTrack != null && currentTrack.getId().equals(trackId)) {
                                    albumArtTexture = textureId;
                                }
                            } finally {
                                loadingAlbumArt = false;
                            }
                        });
                    } else {
                        LOGGER.error("Minecraft client is null, cannot register texture");
                        loadingAlbumArt = false;
                    }
                } else {
                    LOGGER.error("Failed to read image data");
                    loadingAlbumArt = false;
                }
            }
        } catch (IOException e) {
            LOGGER.error("Error loading image: " + e.getMessage());
            loadingAlbumArt = false;
        }
    }

    /**
     * Renders the Spotify element in Text mode
     */
    private void renderTextMode(MatrixStack matrices) {
        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        RenderUtil.drawHUDElement(
                matrices,
                x, y, width, height,
                TEXT_CORNER_RADIUS,
                backgroundAlpha.isVisible() ? backgroundAlpha.getValue().floatValue() / 255f : 0.8f
        );

        if (currentTrack == null) {
            String displayText = "Spotify: Not playing";

            float textHeight = HUDFont.getFontHeight(displayText);
            float elementCenterY = y + (height / 2.0f);
            float textY = elementCenterY - (textHeight / 2.0f) + TEXT_Y_OFFSET;

            HUDFont.drawString(
                    matrices,
                    displayText,
                    x + TEXT_BACKGROUND_PADDING + 0.5f,
                    textY + 0.5f,
                    new Color(0, 0, 0, 180).getRGB()
            );

            HUDFont.drawString(
                    matrices,
                    displayText,
                    x + TEXT_BACKGROUND_PADDING,
                    textY,
                    TEXT_COLOR.getRGB()
            );

            return;
        }

        float textX = x + TEXT_BACKGROUND_PADDING;
        float textY = y + TEXT_BACKGROUND_PADDING + TEXT_Y_OFFSET;
        float lineHeight = HUDFont.getFontHeight("A") + 2;

        if (showTrackName.getValue()) {
            String trackName = "♫ " + currentTrack.getName();

            HUDFont.drawString(
                    matrices,
                    trackName,
                    textX + 0.5f,
                    textY + 0.5f,
                    new Color(0, 0, 0, 180).getRGB()
            );

            HUDFont.drawString(
                    matrices,
                    trackName,
                    textX,
                    textY,
                    TEXT_COLOR.getRGB()
            );

            textY += lineHeight;
        }

        if (showArtist.getValue()) {
            String artist = currentTrack.getArtist();

            HUDFont.drawString(
                    matrices,
                    artist,
                    textX + 0.5f,
                    textY + 0.5f,
                    new Color(0, 0, 0, 180).getRGB()
            );

            HUDFont.drawString(
                    matrices,
                    artist,
                    textX,
                    textY,
                    TEXT_COLOR.getRGB()
            );

            textY += lineHeight;
        }

        if (showTimeInText.getValue() && showProgress.getValue() && currentTrack.getLength() > 0) {
            String progress = formatTime(currentPosition) + " / " + formatTime(currentTrack.getLength());

            HUDFont.drawString(
                    matrices,
                    progress,
                    textX + 0.5f,
                    textY + 0.5f,
                    new Color(0, 0, 0, 180).getRGB()
            );

            HUDFont.drawString(
                    matrices,
                    progress,
                    textX,
                    textY,
                    TEXT_COLOR.getRGB()
            );
        }
    }

    /**
     * Renders the Spotify element in Spotify mode
     */
    private void renderSpotifyMode(MatrixStack matrices) {
        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        // Draw main HUD background
        RenderUtil.drawHUDElement(
                matrices,
                x, y, width, height,
                cornerRadius.getValue().floatValue(),
                backgroundColor.getValue().getAlpha() / 255.0f
        );

        // Draw black rectangle over client color area
        RenderUtil.drawRect(
                matrices,
                x, y,
                x + width, y + height,
                new Color(0, 0, 0, 100).getRGB()
        );

        if (currentTrack == null) {
            String noTrack = "Not playing";
            float textWidth = HUDFont.getStringWidth(noTrack);
            float textHeight = HUDFont.getFontHeight(noTrack);

            HUDFont.drawString(
                    matrices,
                    noTrack,
                    x + (width - textWidth) / 2,
                    y + (height - textHeight) / 2,
                    TEXT_COLOR.getRGB()
            );
            return;
        }

        float contentX = x + PADDING;
        float contentY = y + PADDING;
        float textX = contentX;
        float artSizeValue = artSize.getValue().floatValue();

        if (showArtwork.getValue()) {
            if (albumArtTexture != null) {
                RenderSystem.setShaderTexture(0, albumArtTexture);
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();

                DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
                context.drawTexture(albumArtTexture,
                        (int) contentX, (int) contentY,
                        0, 0,
                        (int) artSizeValue, (int) artSizeValue,
                        (int) artSizeValue, (int) artSizeValue);

                RenderSystem.disableBlend();
            } else {
                RenderUtil.drawRectShader(
                        matrices,
                        contentX, contentY,
                        artSizeValue, artSizeValue,
                        cornerRadius.getValue().floatValue() / 2,
                        1.0f,
                        new Color(60, 60, 60)
                );

                String placeholder = "♫";
                float phWidth = HUDFont.getStringWidth(placeholder);
                float phHeight = HUDFont.getFontHeight(placeholder);

                HUDFont.drawString(
                        matrices,
                        placeholder,
                        contentX + (artSizeValue - phWidth) / 2,
                        contentY + (artSizeValue - phHeight) / 2,
                        TEXT_COLOR.getRGB()
                );
            }

            textX = contentX + artSizeValue + PADDING;
        }

        float textWidth = width - (textX - x) - PADDING * 3 - ARC_RADIUS * 2;

        String trackName = truncateString(currentTrack.getName(), textWidth);
        HUDFont.drawString(
                matrices,
                trackName,
                textX,
                contentY,
                TEXT_COLOR.getRGB()
        );

        String artistName = truncateString(currentTrack.getArtist(), textWidth);
        HUDFont.drawString(
                matrices,
                artistName,
                textX,
                contentY + HUDFont.getFontHeight(trackName) + 2,
                TEXT_COLOR.getRGB()
        );

        // Draw playing indicator/status icon
        float statusX = x + width - PADDING - ARC_RADIUS;
        float statusY = y + PADDING + ARC_RADIUS;

        if (showProgress.getValue() && currentTrack.getLength() > 0) {
            float progress = Math.min(1.0f, Math.max(0f, (float) currentPosition / currentTrack.getLength()));

            // Draw progress as arc
            float arcStartAngle = -90f;
            float arcEndAngle = arcStartAngle + (progress * 360f);

            RenderUtil.drawArc(
                    matrices,
                    statusX, statusY,
                    ARC_RADIUS * 2, ARC_RADIUS * 2,
                    ARC_RADIUS,
                    progressThickness.getValue().floatValue(),
                    arcStartAngle, arcEndAngle,
                    new Color(100, 100, 100, 100), TEXT_COLOR
            );

            // Draw current time inside the arc
            String currentTime = formatTime(currentPosition);
            float timeWidth = HUDFont.getStringWidth(currentTime);
            float timeHeight = HUDFont.getFontHeight(currentTime);

            HUDFont.drawString(
                    matrices,
                    currentTime,
                    statusX - timeWidth / 2,
                    statusY - timeHeight / 2,
                    TEXT_COLOR.getRGB()
            );

            // Display indicator inside the arc only if not showing time
            if (isPlaying) {
                float pulse = (float) (Math.sin(System.currentTimeMillis() / 300.0) * 0.2 + 0.8);
                float animatedSize = 3.0f * pulse;

                drawFilledCircle(
                        matrices,
                        statusX,
                        statusY - ARC_RADIUS / 2 + 2,
                        animatedSize,
                        TEXT_COLOR.getRGB()
                );
            }
        } else {
            // If no progress shown, just show play/pause indicator
            if (isPlaying) {
                float pulse = (float) (Math.sin(System.currentTimeMillis() / 300.0) * 0.2 + 0.8);
                float animatedSize = 5.0f * pulse;

                drawFilledCircle(
                        matrices,
                        statusX,
                        statusY,
                        animatedSize,
                        TEXT_COLOR.getRGB()
                );
            } else {
                float barWidth = 2;
                float barHeight = 6;
                float barSpacing = 2;

                RenderUtil.drawRect(
                        matrices,
                        statusX - barWidth - barSpacing / 2,
                        statusY - barHeight / 2,
                        statusX - barSpacing / 2,
                        statusY + barHeight / 2,
                        TEXT_COLOR.getRGB()
                );

                RenderUtil.drawRect(
                        matrices,
                        statusX + barSpacing / 2,
                        statusY - barHeight / 2,
                        statusX + barWidth + barSpacing / 2,
                        statusY + barHeight / 2,
                        TEXT_COLOR.getRGB()
                );
            }
        }
    }

    /**
     * Draws a filled circle
     */
    private void drawFilledCircle(MatrixStack matrices, float x, float y, float radius, int color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);

        bufferBuilder.vertex(matrix, x, y, 0).color(color);

        int segments = 20;
        for (int i = 0; i <= segments; i++) {
            double angle = Math.PI * 2 * i / segments;
            float cx = (float) (x + Math.cos(angle) * radius);
            float cy = (float) (y + Math.sin(angle) * radius);
            bufferBuilder.vertex(matrix, cx, cy, 0).color(color);
        }

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        RenderSystem.disableBlend();
    }

    /**
     * Truncates a string to fit the given width
     */
    private String truncateString(String input, float maxWidth) {
        if (input == null) return "";
        if (HUDFont.getStringWidth(input) <= maxWidth) {
            return input;
        }

        String ellipsis = "...";
        float ellipsisWidth = HUDFont.getStringWidth(ellipsis);

        StringBuilder result = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (HUDFont.getStringWidth(result.toString() + c + ellipsis) > maxWidth) {
                break;
            }
            result.append(c);
        }

        return result.toString() + ellipsis;
    }

    /**
     * Formats time in milliseconds to MM:SS format
     */
    private String formatTime(int ms) {
        if (ms < 0) ms = 0;
        int seconds = (ms / 1000) % 60;
        int minutes = ms / (1000 * 60);
        return String.format("%d:%02d", minutes, seconds);
    }

    /**
     * Updates the element size based on content and mode
     */
    private void updateSize() {
        float width, height;

        if (displayMode.getValue().getName().equalsIgnoreCase("Text")) {
            // Start with minimum width
            width = 100;

            if (currentTrack != null) {
                if (showTrackName.getValue()) {
                    String trackText = "♫ " + currentTrack.getName();
                    width = Math.max(width, HUDFont.getStringWidth(trackText) + TEXT_BACKGROUND_PADDING * 2);
                }

                if (showArtist.getValue()) {
                    width = Math.max(width, HUDFont.getStringWidth(currentTrack.getArtist()) + TEXT_BACKGROUND_PADDING * 2);
                }

                if (showTimeInText.getValue() && showProgress.getValue()) {
                    String timeText = formatTime(currentPosition) + " / " + formatTime(currentTrack.getLength());
                    width = Math.max(width, HUDFont.getStringWidth(timeText) + TEXT_BACKGROUND_PADDING * 2);
                }
            } else {
                String noTrackText = "Spotify: Not playing";
                width = Math.max(width, HUDFont.getStringWidth(noTrackText) + TEXT_BACKGROUND_PADDING * 2);
            }

            // Calculate height based on content
            height = TEXT_BACKGROUND_PADDING * 2;
            float lineHeight = HUDFont.getFontHeight("A") + 2;

            if (currentTrack == null) {
                height += HUDFont.getFontHeight("Spotify: Not playing");
            } else {
                if (showTrackName.getValue()) {
                    height += lineHeight;
                }

                if (showArtist.getValue()) {
                    height += lineHeight;
                }

                if (showTimeInText.getValue() && showProgress.getValue()) {
                    height += lineHeight;
                }

                // Remove extra padding from last line
                if (height > TEXT_BACKGROUND_PADDING * 2) {
                    height -= 2;
                }
            }
        } else {
            // Spotify mode size calculation
            width = MIN_WIDTH;
            float contentHeight = PADDING * 2;

            // Space for the arc progress
            width += ARC_RADIUS * 2 + PADDING;

            if (showArtwork.getValue()) {
                float artSizeValue = artSize.getValue().floatValue();
                contentHeight = Math.max(contentHeight, artSizeValue + PADDING * 2);
            } else {
                contentHeight = Math.max(contentHeight, HUDFont.getFontHeight("Sample") * 2 + PADDING * 2 + 4);
            }

            // Ensure space for arc progress
            contentHeight = Math.max(contentHeight, ARC_RADIUS * 2 + PADDING * 2);

            height = contentHeight;
        }

        setSize(new Vec2d(width, height));
    }

    @Override
    protected void onEnable() {
        super.onEnable();
        lastUpdateTime = 0;
        lastPositionUpdateTime = 0;
        positionUpdateFailCount = 0;
    }

    @Override
    protected void onDisable() {
        currentTrack = null;
        albumArtTexture = null;
        isPlaying = false;
        clearAlbumArtCache();
        super.onDisable();
    }

    /**
     * Clears the album art cache and releases textures
     */
    private void clearAlbumArtCache() {
        if (mc == null) return;

        for (Identifier textureId : albumArtCache.values()) {
            try {
                RenderSystem.recordRenderCall(() -> {
                    mc.getTextureManager().destroyTexture(textureId);
                });
            } catch (Exception e) {
                /* Ignore errors during cleanup */
            }
        }

        albumArtCache.clear();
        albumArtTexture = null;
    }
}

