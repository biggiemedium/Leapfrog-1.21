package dev.px.leapfrog.Util.Game.Entity;

import dev.px.leapfrog.Util.ADT.Pair;

public class CapeUser {

    private Pair<String, CapeStatus> user;

    public CapeUser(String name, CapeStatus status) {
        this.user = Pair.of(name, status);
    }

    public String getName() {
        return user.getKey();
    }

    public CapeStatus getStatus() {
        return user.getValue();
    }

    public void setStatus(CapeStatus status) {
        this.user = Pair.of(this.getName(), status);
    }

    public enum CapeStatus {
        Developer,
        User
    }
}
