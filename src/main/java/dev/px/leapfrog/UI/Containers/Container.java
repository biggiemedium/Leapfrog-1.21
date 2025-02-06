package dev.px.leapfrog.UI.Containers;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;

import java.util.LinkedList;

public class Container implements Global {

    private Vec2d position;
    private Vec2d size;
    private LinkedList<AbstractComponent> abstractComponents;

    public Container(Vec2d position, Vec2d size) {
        this.position = position;
        this.size = size;
        this.abstractComponents = new LinkedList<>();
    }

    public Vec2d getPosition() {
        return position;
    }

    public void setPosition(Vec2d position) {
        this.position = position;
    }

    public Vec2d getSize() {
        return size;
    }

    public void setSize(Vec2d size) {
        this.size = size;
    }

    public LinkedList<AbstractComponent> getAbstractComponents() {
        return abstractComponents;
    }

    public void setAbstractComponents(LinkedList<AbstractComponent> abstractComponents) {
        this.abstractComponents = abstractComponents;
    }
}
