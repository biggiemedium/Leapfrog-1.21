package dev.px.leapfrog.Util.Spotify.Open;

import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Spotify.Model.Track;
import dev.px.leapfrog.Util.Spotify.Open.Model.AccessTokenResponse;
import dev.px.leapfrog.Util.Spotify.Open.Model.Track.OpenTrack;

import javax.imageio.ImageIO;
import javax.net.ssl.HttpsURLConnection;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * OpenSpotify REST API.
 * Implements the functionality to request the image of a Spotify track.
 */
public class OpenSpotifyAPI implements Global {

    private static final Gson GSON = new Gson();

    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    private static final String URL_API_GEN_ACCESS_TOKEN = "https://open.spotify.com/get_access_token?reason=transport&productType=web_player";
    private static final String URL_API_TRACKS = "https://api.spotify.com/v1/tracks/%s";

    // Fallback URL for album art (doesn't require auth)
    private static final String FALLBACK_IMAGE_URL = "https://i.scdn.co/image/%s";

    private final Executor executor = Executors.newSingleThreadExecutor();

    private final Cache<BufferedImage> imageCache = new Cache<>(10);
    private final Cache<OpenTrack> openTrackCache = new Cache<>(100);
    private final Cache<String> imageUrlCache = new Cache<>(100);

    private AccessTokenResponse accessTokenResponse;
    private boolean accessTokenFailure = false;

    /**
     * Generate an access token asynchronously for the open spotify api
     */
    private void generateAccessTokenAsync(Consumer<AccessTokenResponse> callback) {
        this.executor.execute(() -> {
            try {
                callback.accept(this.generateAccessToken());
            } catch (Exception error) {
                LOGGER.error("Failed to generate access token", error);
            }
        });
    }

    /**
     * Generate an access token for the open spotify api
     */
    private AccessTokenResponse generateAccessToken() throws IOException {
        if (accessTokenFailure) {
            throw new IOException("Access token generation was previously unsuccessful");
        }

        try {
            HttpsURLConnection connection = (HttpsURLConnection) new URL(URL_API_GEN_ACCESS_TOKEN).openConnection();

            connection.addRequestProperty("User-Agent", USER_AGENT);
            connection.addRequestProperty("referer", "https://open.spotify.com/");
            connection.addRequestProperty("app-platform", "WebPlayer");
            connection.addRequestProperty("Accept", "application/json");
            connection.addRequestProperty("Accept-Language", "en-US,en;q=0.9");
            connection.addRequestProperty("Origin", "https://open.spotify.com");
            connection.addRequestProperty("sec-ch-ua", "\"Not_A Brand\";v=\"8\", \"Chromium\";v=\"120\"");
            connection.addRequestProperty("sec-ch-ua-mobile", "?0");
            connection.addRequestProperty("sec-ch-ua-platform", "\"Windows\"");
            connection.addRequestProperty("Sec-Fetch-Dest", "empty");
            connection.addRequestProperty("Sec-Fetch-Mode", "cors");
            connection.addRequestProperty("Sec-Fetch-Site", "same-origin");
            connection.addRequestProperty("Content-Type", "application/json");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                accessTokenFailure = true;
                throw new IOException("Server returned HTTP response code: " + responseCode);
            }

            JsonReader reader = new JsonReader(new InputStreamReader(connection.getInputStream()));
            return GSON.fromJson(reader, AccessTokenResponse.class);
        } catch (Exception e) {
            accessTokenFailure = true;
            throw e;
        }
    }

    /**
     * Request the cover image of the given track asynchronously.
     * If the track is already in the cache, it will be returned.
     *
     * @param track    The track to lookup
     * @param callback Response with the buffered image track
     */
    public void requestImageAsync(Track track, Consumer<BufferedImage> callback) {
        this.requestImageAsync(track.getId(), callback);
    }

    /**
     * Request the cover image of the given track asynchronously.
     * If the track is already in the cache, it will be returned.
     *
     * @param trackId  The track id to lookup
     * @param callback Response with the buffered image track
     */
    public void requestImageAsync(String trackId, Consumer<BufferedImage> callback) {
        // Check cache first for immediate response
        BufferedImage cachedImage = this.imageCache.get(trackId);
        if (cachedImage != null) {
            callback.accept(cachedImage);
            return;
        }

        this.executor.execute(() -> {
            try {
                // First try the fallback method
                BufferedImage image = this.requestImageFallback(trackId);

                // If fallback fails, try the regular method if we don't have token issues
                if (image == null && !accessTokenFailure) {
                    image = this.requestImage(trackId);
                }

                if (image != null) {
                    callback.accept(image);
                }
            } catch (Exception error) {
                LOGGER.error("Error requesting image for track: " + trackId, error);
            }
        });
    }

    /**
     * Request the cover image using fallback method that doesn't require auth
     *
     * @param trackId The track ID to lookup
     * @return The buffered image or null if unavailable
     */
    private BufferedImage requestImageFallback(String trackId) {
        try {
            // Try to extract Spotify image ID from track ID
            String imageId = null;
            String cachedUrl = imageUrlCache.get(trackId);

            if (cachedUrl != null) {
                // Use cached URL if available
                try {
                    BufferedImage image = ImageIO.read(new URL(cachedUrl));
                    if (image != null) {
                        imageCache.push(trackId, image);
                        return image;
                    }
                } catch (Exception e) {
                    LOGGER.error("Failed to load cached album art URL: " + cachedUrl, e);
                }
            }

            // Try common Spotify image ID patterns
            // Most Spotify images are accessible via their CDN with predictable IDs
            String[] possibleImageIds = {
                    trackId,  // Sometimes the track ID itself works
                    trackId.substring(0, Math.min(22, trackId.length())),  // Shortened ID
                    trackId.replace("-", "")  // ID without dashes
            };

            for (String id : possibleImageIds) {
                try {
                    String url = String.format(FALLBACK_IMAGE_URL, id);
                    BufferedImage image = ImageIO.read(new URL(url));
                    if (image != null) {
                        imageCache.push(trackId, image);
                        imageUrlCache.push(trackId, url);
                        return image;
                    }
                } catch (Exception ignored) {
                    // Try next pattern
                }
            }

            return null;
        } catch (Exception e) {
            LOGGER.error("Error in fallback image request for track: " + trackId, e);
            return null;
        }
    }

    /**
     * Request the cover image of the given track synchronously.
     *
     * @param trackId The track id to lookup
     * @return The buffered image of the track or null if it failed
     */
    public BufferedImage requestImage(String trackId) {
        try {
            // Try to get image from cache by track id
            BufferedImage cachedImage = this.imageCache.get(trackId);
            if (cachedImage != null) {
                return cachedImage;
            }

            // Request the image url
            String url = this.requestImageUrl(trackId);
            if (url == null) {
                return null;
            }

            // Save the URL to cache for fallback method
            imageUrlCache.push(trackId, url);

            // Download the image
            BufferedImage image = ImageIO.read(new URL(url));
            if (image == null) {
                throw new IOException("Could not load image: " + url);
            }

            // Cache the image and return it
            this.imageCache.push(trackId, image);
            return image;
        } catch (Exception e) {
            LOGGER.error("Error in image request for track: " + trackId, e);
            return null;
        }
    }

    /**
     * Request the cover image url of the given track.
     *
     * @param trackId The track id to lookup
     * @return The url of the track or null if it failed
     */
    private String requestImageUrl(String trackId) {
        try {
            // Check URL cache first
            String cachedUrl = imageUrlCache.get(trackId);
            if (cachedUrl != null) {
                return cachedUrl;
            }

            // If token access has failed, don't attempt API requests
            if (accessTokenFailure) {
                return null;
            }

            // Request track information
            OpenTrack openTrack = this.requestOpenTrack(trackId);
            if (openTrack == null || openTrack.album == null ||
                    openTrack.album.images == null || openTrack.album.images.isEmpty()) {
                return null;
            }

            // Get largest image url
            String url = openTrack.album.images.get(0).url;
            if (url != null) {
                imageUrlCache.push(trackId, url);
            }
            return url;
        } catch (Exception e) {
            LOGGER.error("Error getting image URL for track: " + trackId, e);
            return null;
        }
    }

    /**
     * Request the track information of the given track.
     *
     * @param trackId The track id to lookup
     */
    public OpenTrack requestOpenTrack(String trackId) {
        try {
            OpenTrack cachedOpenTrack = this.openTrackCache.get(trackId);
            if (cachedOpenTrack != null) {
                return cachedOpenTrack;
            }

            if (accessTokenFailure) {
                return null;
            }

            // Create REST API url
            String url = String.format(URL_API_TRACKS, trackId);
            OpenTrack openTrack = this.request(url, OpenTrack.class, true);

            // Cache the open track and return it
            if (openTrack != null) {
                this.openTrackCache.push(trackId, openTrack);
            }
            return openTrack;
        } catch (Exception e) {
            LOGGER.error("Error getting track info for: " + trackId, e);
            return null;
        }
    }

    /**
     * Request the open spotify api with the given url
     *
     * @param url                       The url to request
     * @param clazz                     The class to parse the response to
     * @param canGenerateNewAccessToken It will try again once if it fails
     * @param <T>                       The type of the response
     * @return The parsed response
     */
    @SuppressWarnings("unchecked")
    public <T> T request(String url, Class<?> clazz, boolean canGenerateNewAccessToken) {
        if (accessTokenFailure) {
            return null;
        }

        try {
            // Generate access token if not present
            if (this.accessTokenResponse == null) {
                this.accessTokenResponse = this.generateAccessToken();
            }

            // Connect
            HttpsURLConnection connection = (HttpsURLConnection) new URL(url).openConnection();
            connection.addRequestProperty("User-Agent", USER_AGENT);
            connection.addRequestProperty("referer", "https://open.spotify.com/");
            connection.addRequestProperty("app-platform", "WebPlayer");
            connection.addRequestProperty("origin", "https://open.spotify.com");
            connection.addRequestProperty("Accept", "application/json");
            connection.addRequestProperty("Accept-Language", "en-US,en;q=0.9");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            // Add access token
            if (this.accessTokenResponse != null) {
                connection.addRequestProperty("authorization", "Bearer " + this.accessTokenResponse.accessToken);
            }

            // Access token outdated
            if (connection.getResponseCode() / 100 != 2) {
                // Prevent infinite loop
                if (canGenerateNewAccessToken) {
                    // Generate new access token
                    this.accessTokenResponse = this.generateAccessToken();

                    // Try again
                    return this.request(url, clazz, false);
                } else {
                    // Request failed twice
                    return null;
                }
            }

            // Read response
            JsonReader reader = new JsonReader(new InputStreamReader(
                    connection.getInputStream(),
                    StandardCharsets.UTF_8
            ));

            return (T) GSON.fromJson(reader, clazz);
        } catch (Exception e) {
            if (e instanceof IOException && e.getMessage() != null &&
                    e.getMessage().contains("Access token generation was previously unsuccessful")) {
                // Silent failure for known issue
            } else if (!accessTokenFailure) {
                LOGGER.error("API request error for: " + url, e);
            }
            return null;
        }
    }

    /**
     * Reset access token failure status for next session
     */
    public void resetTokenFailure() {
        accessTokenFailure = false;
        accessTokenResponse = null;
    }

    public Cache<BufferedImage> getImageCache() {
        return this.imageCache;
    }

    public Cache<OpenTrack> getOpenTrackCache() {
        return this.openTrackCache;
    }

    public boolean hasAccessTokenFailure() {
        return accessTokenFailure;
    }
}