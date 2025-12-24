package dev.px.leapfrog.Event.Client;

import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Util.ADT. EntityTracker.Social.Relationship;
import dev.px.leapfrog.Util.ADT.EntityTracker.Social. SocialProfile;

public class UpdateSocialProfileEvent extends Event {
    private final SocialProfile profile;
    private final String name;
    private final Relationship oldRelationship;
    private final Relationship newRelationship;

    public UpdateSocialProfileEvent(SocialProfile profile, Relationship oldRelationship, Relationship newRelationship) {
        this.profile = profile;
        this.name = profile.getName();
        this.oldRelationship = oldRelationship;
        this.newRelationship = newRelationship;
    }

    public SocialProfile getProfile() {
        return profile;
    }

    public String getName() {
        return name;
    }

    public Relationship getOldRelationship() {
        return oldRelationship;
    }

    public Relationship getNewRelationship() {
        return newRelationship;
    }
}
