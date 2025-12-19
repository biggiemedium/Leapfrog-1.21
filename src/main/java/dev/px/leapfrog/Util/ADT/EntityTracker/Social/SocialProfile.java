package dev.px.leapfrog.Util.ADT.EntityTracker.Social;

public class SocialProfile {

    private final String name;
    private Relationship relation;

    public SocialProfile(String name, Relationship relation) {
        this.name = name;
        this.relation = relation;
    }

    public String getName() {
        return name;
    }

    public Relationship getRelation() {
        return relation;
    }

    public void setRelation(Relationship relation) {
        this.relation = relation;
    }

}
