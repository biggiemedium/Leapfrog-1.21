package dev.px.leapfrog.Module.Impl.Combat.velocity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Module.Impl.Combat.Velocity;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.mixin.Accessor.IMixinClientWorld;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class GrimThreeVelocity extends Mode<Velocity> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public GrimThreeVelocity(String name, Velocity parent) {
        super(name, parent);
    }

    @Subscribe
    public void onPacket(PacketReceiveEvent event) {
        if (isNullCheck()) return;

        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket packet) {
            if (packet.getEntityId() != mc.player.getId()) {
                return;
            }

            if(isPhased()) {
                event.cancel();
            }
        } else if(event.getPacket() instanceof ExplosionS2CPacket packet) {
            if(isPhased()) {
                event.cancel();
            }

            if(event.isCancelled()) {
                mc.execute(() -> {
                    ((IMixinClientWorld) mc.world).playSoundHook(
                            packet.getX(), packet.getY(), packet.getZ(),
                            SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                            SoundCategory.BLOCKS,
                            4.0f,
                            (1.0f + (ThreadLocalRandom.current().nextFloat() - ThreadLocalRandom.current().nextFloat()) * 0.2f) * 0.7f,
                            false,
                            ThreadLocalRandom.current().nextLong()
                    );
                });
            }
        } else if(event.getPacket() instanceof BundleS2CPacket packet) {
            List<Packet<?>> allowedBundle = new ArrayList<>();

            for (Packet<?> p : packet.getPackets()) {
                if(p instanceof ExplosionS2CPacket p1) {
                    mc.execute(() -> {
                        ((IMixinClientWorld) mc.world).playSoundHook(
                                p1.getX(), p1.getY(), p1.getZ(),
                                SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                                SoundCategory.BLOCKS,
                                4.0f,
                                (1.0f + (ThreadLocalRandom.current().nextFloat() - ThreadLocalRandom.current().nextFloat()) * 0.2f) * 0.7f,
                                false,
                                ThreadLocalRandom.current().nextLong()
                        );
                    });

                }
                if(isPhased()) {
                    continue;
                }

            }
        } else if(event.getPacket() instanceof EntityDamageS2CPacket packet
                && packet.entityId() == mc.player.getId()
                && isPhased()
        ) {
            this.getParent().sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(false));
            this.getParent().sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true));
        }

    }

    private boolean isPhased() {
        return MathUtil.getAllInBox(mc.player.getBoundingBox())
                .stream()
                .anyMatch(blockPos -> !mc.world.getBlockState(blockPos).isReplaceable());
    }
}
