package dev.px.leapfrog.Util.Spotify.Open.Model.Track;

import com.google.gson.annotations.SerializedName;

public class Artist {

    @SerializedName("external_urls")
    public ExternalUrls externalUrls;
    public String href;
    public String id;
    public String name;
    public String type;
    public String uri;

}
