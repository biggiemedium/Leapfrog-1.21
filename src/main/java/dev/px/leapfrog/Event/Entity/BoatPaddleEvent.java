package dev.px.leapfrog.Event.Entity;

import dev.px.leapfrog.Event.Event;
import net.minecraft.entity.vehicle.BoatEntity;

public class BoatPaddleEvent extends Event {
    public enum PaddleSide {
        LEFT, RIGHT
    }

    private final BoatEntity boat;
    private final PaddleSide side;
    private final boolean originalPressing;
    private boolean pressing;

    public BoatPaddleEvent(BoatEntity boat, PaddleSide side, boolean originalPressing) {
        this.boat = boat;
        this.side = side;
        this.originalPressing = originalPressing;
        this.pressing = originalPressing;
    }

    public BoatEntity getBoat() {
        return boat;
    }

    public PaddleSide getSide() {
        return side;
    }

    public boolean getOriginalPressing() {
        return originalPressing;
    }

    public boolean isPressing() {
        return pressing;
    }

    public void setPressing(boolean pressing) {
        this.pressing = pressing;
    }
}