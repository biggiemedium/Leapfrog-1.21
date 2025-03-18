package dev.px.leapfrog.Util.Network;

import net.minecraft.util.math.Vec3d;

/**
 * @author xgraza
 * @since 1.0
 * Yoink
 */
public class RubberBandData {

    private final Vec3d position;
    private final long timeMS;
    private final int teleportID;

    public RubberBandData(Vec3d position, long timeMS, int teleportID) {
        this.position = position;
        this.timeMS = timeMS;
        this.teleportID = teleportID;
    }

    public Vec3d getPosition() {
        return position;
    }

    public long getTimeMS() {
        return timeMS;
    }

    public int getTeleportID() {
        return teleportID;
    }

    public long timeSince() {
        return System.currentTimeMillis() - timeMS;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        RubberBandData that = (RubberBandData) obj;
        return timeMS == that.timeMS &&
                teleportID == that.teleportID &&
                (position == null ? that.position == null : position.equals(that.position));
    }

    @Override
    public int hashCode() {
        int result = position != null ? position.hashCode() : 0;
        result = 31 * result + (int) (timeMS ^ (timeMS >>> 32));
        result = 31 * result + teleportID;
        return result;
    }

    @Override
    public String toString() {
        return "SetbackData{" +
                "position=" + position +
                ", timeMS=" + timeMS +
                ", teleportID=" + teleportID +
                '}';
    }

}
