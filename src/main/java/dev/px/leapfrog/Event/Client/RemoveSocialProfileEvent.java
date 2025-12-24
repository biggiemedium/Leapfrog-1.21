package dev.px.leapfrog.Event.Client;

import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Util.ADT. EntityTracker.Social.Relationship;
import dev.px.leapfrog.Util.ADT.EntityTracker.Social. SocialProfile;

public class RemoveSocialProfileEvent extends Event {
    private final SocialProfile profile;
    private final String name;
    private final Relationship previousRelationship;

    public RemoveSocialProfileEvent(SocialProfile profile) {
        this.profile = profile;
        this.name = profile.getName();
        this.previousRelationship = profile.getRelation();
    }

    public RemoveSocialProfileEvent(String name, Relationship previousRelationship) {
        this.profile = null;
        this.name = name;
        this.previousRelationship = previousRelationship;
    }

    public SocialProfile getProfile() {
        return profile;
    }

    public String getName() {
        return name;
    }

    public Relationship getPreviousRelationship() {
        return previousRelationship;
    }
}
