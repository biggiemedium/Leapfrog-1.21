package dev.px.leapfrog.Util.Game.Entity;

import java.util.UUID;

/**
 * Represents a player who has a custom cape
 * Identifies players by UUID primarily, with name as secondary identifier
 */
public class CapeUser {
    private UUID uuid;
    private String name;
    private CapeStatus status;

    /**
     * Creates a cape user with both UUID and name identifiers
     *
     * @param uuid UUID of the player
     * @param name Name of the player
     * @param status Cape status/type
     */
    public CapeUser(UUID uuid, String name, CapeStatus status) {
        this.uuid = uuid;
        this.name = name;
        this.status = status;
    }

    /**
     * Legacy constructor for compatibility
     *
     * @param name Name of the player
     * @param status Cape status/type
     */
    public CapeUser(String name, CapeStatus status) {
        this.name = name;
        this.status = status;
    }

    /**
     * Gets the UUID of this cape user
     *
     * @return Player UUID
     */
    public UUID getUuid() {
        return uuid;
    }

    /**
     * Sets the UUID of this cape user
     *
     * @param uuid New UUID
     */
    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    /**
     * Gets the name of this cape user
     *
     * @return Player name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of this cape user
     *
     * @param name New player name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the current cape status
     *
     * @return Cape status
     */
    public CapeStatus getStatus() {
        return status;
    }

    /**
     * Sets the cape status
     *
     * @param status New status
     */
    public void setStatus(CapeStatus status) {
        this.status = status;
    }

    /**
     * Gets the resource path for this cape based on status
     *
     * @return Path to cape texture
     */
    public String getCapePath() {
        switch (status) {
            case Developer:
                return "capes/devcape.png";
            case User:
                return "capes/usercape.png";
            case Staff:
                return "capes/staff.png";
            case VIP:
                return "capes/vip.png";
            case Supporter:
                return "capes/supporter.png";
            default:
                return "capes/default.png";
        }
    }

    /**
     * Available cape types/statuses
     */
    public enum CapeStatus {
        Developer,
        User,
        Supporter,
        VIP,
        Staff
    }
}