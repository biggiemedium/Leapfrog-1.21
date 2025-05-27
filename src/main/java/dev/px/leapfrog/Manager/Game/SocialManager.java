package dev.px.leapfrog.Manager.Game;

import dev.px.leapfrog.Util.Game.Entity.Friend;
import dev.px.leapfrog.Util.Global;

import java.util.ArrayList;
import java.util.function.Supplier;

public class SocialManager extends ArrayList<Friend> implements Global {

    public SocialManager() {

    }

    public void addFriend(String name) {
        this.add(new Friend(name));
    }

    public void removeFriend(String name) {
        this.removeIf(f -> f.getName().equalsIgnoreCase(name));
    }

    public boolean isFriend(Supplier<String> name) {
        return this.stream().anyMatch(f -> f.getName().equalsIgnoreCase(name.get()));
    }

    public boolean isFriend(String name) {
        return this.stream().anyMatch(f -> f.getName().equalsIgnoreCase(name));
    }
}
