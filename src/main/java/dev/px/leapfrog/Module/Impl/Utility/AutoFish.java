package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.mixin.Accessor.IMixinMinecraftClient;
import jdk.jshell.execution.Util;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;

@Module.ModuleInterface(name = "Auto Fish", type = Type.Utility, description = "Automatically fishes for you")
public class AutoFish extends Module {

    private BooleanSetting openInventory = new BooleanSetting("Open inventory", this, true);
    private NumberSetting castDelay = new NumberSetting("Cast Delay", this, 15, 10, 25, 0);
    private NumberSetting maxSoundDistance = new NumberSetting("Sound Distance", this, 2, 0, 5, 1);

    private boolean autoReel;
    private int autoReelTicks;
    private int autoCastTicks;

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck() || mc.interactionManager == null) return;
        if (event.getStage() != Event.Stage.Pre) {
            return;
        }
        if (mc.currentScreen == null || mc.currentScreen instanceof ChatScreen
                || openInventory.getValue()) {
            if (mc.player.getMainHandStack().getItem() != Items.FISHING_ROD) {
                return;
            }
            FishingBobberEntity fishHook = mc.player.fishHook;
            if ((fishHook == null || fishHook.getHookedEntity() != null)
                    && autoCastTicks <= 0) {

                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                autoCastTicks = castDelay.getValue().intValue();
                return;
            }
            if (autoReel) {
                if (autoReelTicks <= 0) {
                    mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                    mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                    autoReel = false;
                    return;
                }
                autoReelTicks--;
            }
        }
        autoCastTicks--;
    }

    @Subscribe
    public void onPacket(PacketReceiveEvent event) {
        if(isNullCheck()) return;

        if (event.getPacket() instanceof PlaySoundS2CPacket packet
                && packet.getSound().value() == SoundEvents.ENTITY_FISHING_BOBBER_SPLASH
                && mc.player.getMainHandStack().getItem() == Items.FISHING_ROD) {
            FishingBobberEntity fishHook = mc.player.fishHook;
            if (fishHook == null || fishHook.getPlayerOwner() != mc.player) {
                return;
            }
            double dist = fishHook.squaredDistanceTo(packet.getX(),
                    packet.getY(), packet.getZ());
            if (dist <= maxSoundDistance.getValue().floatValue()) {
                autoReel = true;
                autoReelTicks = 4;
            }
        }
    }


}
