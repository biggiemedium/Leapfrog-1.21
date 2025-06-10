package dev.px.leapfrog.Event.World;

import dev.px.leapfrog.Event.Event;
import net.minecraft.world.chunk.WorldChunk;

public class WorldLoadChunkEvent extends Event {

    private WorldChunk chunk;

    public WorldLoadChunkEvent(WorldChunk chunk) {
        this.chunk = chunk;
    }

    public WorldChunk getChunk() {
        return chunk;
    }

    public void setChunk(WorldChunk chunk) {
        this.chunk = chunk;
    }
}
