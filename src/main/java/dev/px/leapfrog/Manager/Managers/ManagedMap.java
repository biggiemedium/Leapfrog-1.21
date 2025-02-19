package dev.px.leapfrog.Manager.Managers;

import dev.px.leapfrog.Manager.Manager;

import java.util.HashMap;

public class ManagedMap<K, V> extends HashMap<K, V> implements Manager {

    public ManagedMap() {

    }

    @Override
    public void register(Object value) {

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
