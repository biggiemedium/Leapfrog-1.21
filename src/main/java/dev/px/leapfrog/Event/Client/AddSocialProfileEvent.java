package dev.px.leapfrog.Event.Client;

import dev.px.leapfrog.Event. Event;
import dev.px.leapfrog. Util.ADT. EntityTracker. Social. Relationship;
import dev.px.leapfrog. Util.ADT.EntityTracker.Social.SocialProfile;

public class AddSocialProfileEvent extends Event {
    private final SocialProfile profile;
    private final String name;
    private final Relationship relationship;

    public AddSocialProfileEvent(SocialProfile profile) {
        this.profile = profile;
        this.name = profile.getName();
        this.relationship = profile.getRelation();
    }

    public AddSocialProfileEvent(String name, Relationship relationship) {
        this.profile = null;
        this.name = name;
        this.relationship = relationship;
    }

    public SocialProfile getProfile() {
        return profile;
    }

    public String getName() {
        return name;
    }

    public Relationship getRelationship() {
        return relationship;
    }
}