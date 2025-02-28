package dev.px.leapfrog.Manager;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Interfaces.Named;
import dev.px.leapfrog.Util.Release.Release;
import dev.px.leapfrog.Util.Release.ReleaseUtil;

import java.util.ArrayList;
import java.util.List;

public interface Manager<T> {

    void register(T value);

    void getByName(String name);

    void getByClass(Class<T> clazz);

    boolean isRegistered();

}
