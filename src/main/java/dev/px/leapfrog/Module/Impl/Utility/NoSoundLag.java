package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

@Module.ModuleInterface(name = "No Sound Lag", type = Type.Utility, description = "Prevents sound desync")
public class NoSoundLag extends Module {

    private final static Set<@NotNull RegistryEntry<SoundEvent>> LAG_SOUNDS = Set.of(
            SoundEvents.ITEM_ARMOR_EQUIP_GENERIC,
            SoundEvents.ITEM_ARMOR_EQUIP_ELYTRA,
            SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
            SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND,
            SoundEvents.ITEM_ARMOR_EQUIP_IRON,
            SoundEvents.ITEM_ARMOR_EQUIP_GOLD,
            SoundEvents.ITEM_ARMOR_EQUIP_CHAIN,
            SoundEvents.ITEM_ARMOR_EQUIP_LEATHER
    );

    @Subscribe
    public void onPacket(PacketReceiveEvent event) {
        if (event.getPacket() instanceof PlaySoundFromEntityS2CPacket packet
                && LAG_SOUNDS.contains(packet.getSound().value())
                || event.getPacket() instanceof PlaySoundS2CPacket packet2
                && LAG_SOUNDS.contains(packet2.getSound().value())) {
            event.cancel();
        }
    }

}
