package dev.px.leapfrog.Manager.Entity;

import dev.px.leapfrog.Util.Entity.Friend;
import dev.px.leapfrog.Util.Global;

import java.util.ArrayList;

public class SocialManager extends ArrayList<Friend>  implements Global {

    private ArrayList<Friend> friends = new ArrayList<>();

    public SocialManager() {

    }

    public void addFriend(String name) {
        this.add(new Friend(name));
    }

    public void removeFriend(String name) {
        this.removeIf(f -> f.getName().equalsIgnoreCase(name));
    }

    public boolean isFriend(String name) {
        return this.stream().anyMatch(f -> f.getName().equalsIgnoreCase(name));
    }
}
