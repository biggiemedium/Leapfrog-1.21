package dev.px.leapfrog.Manager.Managers;


import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Manager;
import dev.px.leapfrog.Util.Interfaces.Feature;
import dev.px.leapfrog.Util.Release.Beta;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.Util.Release.Release;

import java.util.ArrayList;

public class ManagedList<T> extends ArrayList<T> implements Manager<T> {

    public ManagedList() {

    }

    @Override
    public void register(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Cannot register null value");
        }

        if (Leapfrog.RELEASE == Release.RELEASE && (value.getClass().isAnnotationPresent(Development.class) || value.getClass().isAnnotationPresent(Beta.class) )) {
            Leapfrog.LOGGER.info("Skipping development item: " + value.getClass().getSimpleName());
            return;
        }

        if (Leapfrog.RELEASE == Release.BETA && value.getClass().isAnnotationPresent(Development.class)) {
            Leapfrog.LOGGER.info("Skipping development item: " + value.getClass().getSimpleName());
            return;
        }

        this.add(value);
        Leapfrog.LOGGER.info("Registered: " + value.getClass().getSimpleName());
    }

    @Override
    public void getByName(String name) {
    }

    @Override
    public void getByClass(Class clazz) {

    }

    @Override
    public boolean isRegistered() {
        return false;
    }
}
