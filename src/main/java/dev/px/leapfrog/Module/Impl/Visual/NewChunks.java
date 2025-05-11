package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Release.Beta;
import net.minecraft.network.packet.c2s.play.AcknowledgeChunksC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.world.chunk.Chunk;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Beta
@Module.ModuleInterface(name = "New Chunks", type = Type.Visual, description = "Displays chunks that are being loaded for the first time")
public class NewChunks extends Module {

    public NewChunks() {

    }

    private List<Vec2d> chunkData = new ArrayList<>();

    @Subscribe
    public void onPacket(PacketReceiveEvent event) {
        if(isNullCheck()) return;
        if(event.getPacket() instanceof AcknowledgeChunksC2SPacket) return;

        if(!(event.getPacket() instanceof AcknowledgeChunksC2SPacket)
                && !(event.getPacket() instanceof PlayerMoveC2SPacket)
                && event.getPacket() instanceof ChunkDataS2CPacket chunkPacket) {


        }

    }
}
