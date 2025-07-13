package dev.px.leapfrog.Util.Math.Waypoints;

import dev.px.leapfrog.Manager.Client.StashManager;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;

public class Stash extends Waypoint {
    private StashType type;
    private SecurityLevel securityLevel;
    private StashStatus status;
    private HashMap<String, Integer> items; // Item name -> quantity
    private String notes;
    private long lastVisited;
    private String owner;

    public Stash(String name, Vec3d position, StashType type) {
        this(name, position, type, 0);
    }

    public Stash(String name, Vec3d position, StashType type, int dimension) {
        super(name, position, dimension);
        this.type = type;
        this.securityLevel = SecurityLevel.MEDIUM;
        this.status = StashStatus.ACTIVE;
        this.items = new HashMap<>();
        this.notes = "";
        this.lastVisited = System.currentTimeMillis();
        this.owner = "";
    }

    public StashType getType() {
        return type;
    }

    public void setType(StashType type) {
        this.type = type;
    }

    public SecurityLevel getSecurityLevel() {
        return securityLevel;
    }

    public void setSecurityLevel(SecurityLevel securityLevel) {
        this.securityLevel = securityLevel;
    }

    public StashStatus getStatus() {
        return status;
    }

    public void setStatus(StashStatus status) {
        this.status = status;
    }

    public HashMap<String, Integer> getItems() {
        return items;
    }

    public void addItem(String itemName, int quantity) {
        items.put(itemName, items.getOrDefault(itemName, 0) + quantity);
    }

    public void removeItem(String itemName, int quantity) {
        int current = items.getOrDefault(itemName, 0);
        if (current <= quantity) {
            items.remove(itemName);
        } else {
            items.put(itemName, current - quantity);
        }
    }

    public void setItemQuantity(String itemName, int quantity) {
        if (quantity <= 0) {
            items.remove(itemName);
        } else {
            items.put(itemName, quantity);
        }
    }

    public boolean hasItem(String itemName) {
        return items.containsKey(itemName) && items.get(itemName) > 0;
    }

    public int getItemQuantity(String itemName) {
        return items.getOrDefault(itemName, 0);
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public long getLastVisited() {
        return lastVisited;
    }

    public void setLastVisited(long lastVisited) {
        this.lastVisited = lastVisited;
    }

    public void updateLastVisited() {
        this.lastVisited = System.currentTimeMillis();
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public boolean isCompromised() {
        return status == StashStatus.COMPROMISED || status == StashStatus.RAIDED;
    }

    public boolean isActive() {
        return status == StashStatus.ACTIVE;
    }

    @Override
    public String toString() {
        return String.format("Stash{name='%s', type=%s, status=%s, position=%s, dimension=%d}",
                getName(), type, status, getPosition(), getDimension());
    }
}
