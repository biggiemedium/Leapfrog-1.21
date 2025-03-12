package dev.px.leapfrog.Manager.Client;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Spotify.Model.Track;
import dev.px.leapfrog.Util.Spotify.Open.Cache;
import dev.px.leapfrog.Util.Spotify.Open.OpenSpotifyAPI;
import dev.px.leapfrog.Util.Spotify.SpotifyAPI;
import dev.px.leapfrog.Util.Spotify.SpotifyAPIFactory;
import dev.px.leapfrog.Util.Spotify.SpotifyListener;

import java.awt.image.BufferedImage;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

public class SpotifyManager implements Global {

    private SpotifyAPI API;
    private OpenSpotifyAPI openAPI;

    public SpotifyManager() {
        API = SpotifyAPIFactory.createInitialized();
        openAPI = API.getOpenAPI();
        if (!API.isInitialized()) {
            API.initialize();
        }
        init();

    }

    public void init() {
        API.registerListener(new SpotifyListener() {
            @Override
            public void onConnect() {
                LOGGER.info("Connected to spotify");
            }

            @Override
            public void onTrackChanged(Track track) {
                LOGGER.info("Changing tracks...");
            }

            @Override
            public void onPositionChanged(int position) {
                if (!API.hasTrack()) {
                    return;
                }


                int length = API.getTrack().getLength();
                float percentage = 100.0F / length * position;

                LOGGER.info("Position changed: %s of %s (%d%%)\n", formatDuration(position), formatDuration(length), (int) percentage);
            }

            @Override
            public void onPlayBackChanged(boolean isPlaying) {
                LOGGER.info(isPlaying ? "Song started playing" : "Song stopped");
            }

            @Override
            public void onSync() {

            }

            @Override
            public void onDisconnect(Exception exception) {
                LOGGER.info("Disconnected from spotify");
            }
        });
    }


    public Cache<BufferedImage> getImage() {
        return getOpenSpotifyAPI().getImageCache();
    }


    public SpotifyAPI getAPI() {
        return API;
    }

    public OpenSpotifyAPI getOpenSpotifyAPI() {
        return openAPI;
    }

    public static String formatDuration(long ms) {
        Duration duration = Duration.ofMillis(ms);
        return String.format("%sm %ss", duration.toMinutes(), duration.getSeconds() - TimeUnit.MINUTES.toSeconds(duration.toMinutes()));
    }

}
