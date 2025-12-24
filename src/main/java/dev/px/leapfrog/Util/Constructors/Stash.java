package dev.px.leapfrog. Util.Constructors;

import net.minecraft.util.math.BlockPos;
import net. minecraft.registry.RegistryKey;
import net.minecraft.world.World;

public class Stash {

    private final BlockPos pos;
    private final RegistryKey<World> dimension;
    private final int chestCount;

    private String tag;      // e.g.  "DUPE", "BACKUP", "TEMP" - MUTABLE
    private String note;     // MUTABLE
    private String serverIp; // Server IP where stash was logged - MUTABLE

    private boolean burned;         // stash compromised
    private final long createdAt;   // unix millis

    public Stash(BlockPos pos,
                 RegistryKey<World> dimension,
                 int chestCount,
                 String tag,
                 String note) {
        this(pos, dimension, chestCount, tag, note, null);
    }

    public Stash(BlockPos pos,
                 RegistryKey<World> dimension,
                 int chestCount,
                 String tag,
                 String note,
                 String serverIp) {

        this.pos = pos;
        this.dimension = dimension;
        this.chestCount = chestCount;
        this.tag = tag != null ? tag : "GENERAL";
        this.note = note != null ? note : "";
        this.serverIp = serverIp != null ? serverIp : "";

        this.burned = false;
        this.createdAt = System.currentTimeMillis();
    }

    public BlockPos getPos() {
        return pos;
    }

    public RegistryKey<World> getDimension() {
        return dimension;
    }

    public int getChestCount() {
        return chestCount;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag != null ? tag :  "GENERAL";
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note != null ?  note : "";
    }

    public String getServerIp() {
        return serverIp;
    }

    public void setServerIp(String serverIp) {
        this.serverIp = serverIp != null ? serverIp : "";
    }

    public boolean isBurned() {
        return burned;
    }

    public void markBurned() {
        this.burned = true;
    }

    public void unburn() {
        this.burned = false;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}