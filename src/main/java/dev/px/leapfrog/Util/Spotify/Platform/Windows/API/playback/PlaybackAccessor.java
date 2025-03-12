package dev.px.leapfrog.Util.Spotify.Platform.Windows.API.playback;

public interface PlaybackAccessor {
    boolean update();

    boolean isValid();

    int getLength();

    int getPosition();

    boolean isPlaying();

    default boolean hasTrackLength() {
        return this.getLength() > 0;
    }

    default boolean hasTrackPosition() {
        return this.getPosition() >= 0 && (!this.hasTrackLength() || this.getPosition() <= this.getLength());
    }
}
