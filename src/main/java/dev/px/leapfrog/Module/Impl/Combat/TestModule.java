package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.NoSlow.PlayerSlowDownEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Player.Reach.PlayerBlockReachEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.UI.Notification.NotificationType;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.Util.Render.ChatUtil;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.client.render.entity.SkeletonEntityRenderer;
import net.minecraft.client.render.entity.model.SkeletonEntityModel;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.component.type.FoodComponents;
import net.minecraft.item.BlockItem;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.LinkedList;
import java.util.Queue;

@Development
@Module.ModuleInterface(name = "Test Module", type = Type.Combat, description = "Test Module", keyBind = 71)
public class TestModule extends Module {

    private BooleanSetting debug = new BooleanSetting("Debug",this, false);
    private ModeSetting mode = new ModeSetting("Mode", this)
            .add(new SubMode("Slot"))
            .add(new SubMode("Packet"))
            .add(new SubMode("Combined"))
            .setDefault("Slot");
    private final NumberSetting switchRate = new NumberSetting("Switch Rate", this, 2, 1, 4, 1);

    private Hand lastUsedHand = Hand.MAIN_HAND;
    private int originalSlot = -1;
    private int tickCounter = 0;

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck()) return;

        tickCounter++;

        if(event.getStage() == Event.Stage.Pre) {
            // Main bypass logic in Pre stage
            if(mc.player.isUsingItem() && !mc.player.isSneaking()) {
                lastUsedHand = mc.player.getActiveHand();

                // Different patterns based on selected mode
                if(mode.getValue().getName().equalsIgnoreCase("SLOT") || mode.getValue().getName().equalsIgnoreCase("COMBINED")) {
                    if(tickCounter % switchRate.getValue().intValue() == 0) {
                        // Store original slot
                        originalSlot = mc.player.getInventory().selectedSlot;

                        // Switch to a different slot
                        int newSlot = (originalSlot + 1) % 9;
                        mc.player.getInventory().selectedSlot = newSlot;
                    }
                }

                if(mode.getValue().getName().equalsIgnoreCase("PACKET") || mode.getValue().getName().equalsIgnoreCase("COMBINED")) {
                    if(tickCounter % 2 == 0) {
                        sendStopUsingItemPacket();
                    }
                }
            }
        } else {
            // Post stage - restore state and send packets
            if(mc.player.isUsingItem() || originalSlot != -1) {
                // Switch back to original slot if needed
                if(originalSlot != -1) {
                    mc.player.getInventory().selectedSlot = originalSlot;
                    originalSlot = -1;
                }

                // Re-use item if we're in PACKET mode and just stopped using
                if((mode.getValue().getName().equalsIgnoreCase("PACKET") || mode.getValue().getName().equalsIgnoreCase("COMBINED"))
                        && tickCounter % 2 == 1 && !mc.player.isUsingItem()) {
                    resumeItemUsage(lastUsedHand);
                }
            }
        }
    }

    @Subscribe
    public void onSlow(PlayerSlowDownEvent event) {
        if(slowCheck()) {
            // Remove all slowdown effects
            event.setMultiplier(1.0f, 1.0f);
            event.cancel();

            if(debug.getValue()) {
                Leapfrog.NOTIFICATION.show("GrimNoSlow", "Canceled slowdown", NotificationType.INFO);
            }
        }
    }

    /**
     * Determines if slow effects should be bypassed
     */
    private boolean slowCheck() {
        return !mc.player.isRiding() && !mc.player.isSneaking() && mc.player.isUsingItem();
    }

    /**
     * Sends packet to stop using the current item
     */
    private void sendStopUsingItemPacket() {
        PlayerActionC2SPacket packet = new PlayerActionC2SPacket(
                PlayerActionC2SPacket.Action.RELEASE_USE_ITEM,
                BlockPos.ORIGIN,
                Direction.DOWN);

        mc.getNetworkHandler().sendPacket(packet);

        if(debug.getValue()) {
            Leapfrog.NOTIFICATION.show("GrimNoSlow", "Released item use", NotificationType.INFO);
        }
    }

    /**
     * Resume item usage with appropriate packet
     */
    private void resumeItemUsage(Hand hand) {
        if(mc.player.getStackInHand(hand).isEmpty()) return;

        if(mc.player.getStackInHand(hand).getComponents() instanceof FoodComponents) {
            // For food items, use PlayerInteractItemC2SPacket with proper rotation values
            PlayerInteractItemC2SPacket packet = new PlayerInteractItemC2SPacket(
                    hand,
                    0, // sequence number
                    mc.player.getYaw(),
                    mc.player.getPitch()
            );
            mc.getNetworkHandler().sendPacket(packet);
        } else {
            // For other items, use block interaction
            Vec3d eyePos = mc.player.getEyePos();
            Vec3d lookVec = mc.player.getRotationVec(1.0f);
            double reach = 4.5;
            Vec3d endPos = eyePos.add(lookVec.multiply(reach));

            BlockHitResult hitResult = new BlockHitResult(
                    endPos,
                    Direction.getFacing(lookVec.x, lookVec.y, lookVec.z),
                    BlockPos.ORIGIN,
                    false);

            // Send packet with sequence number
            mc.getNetworkHandler().sendPacket(new PlayerInteractBlockC2SPacket(hand, hitResult, 0));
        }

        if(debug.getValue()) {
            Leapfrog.NOTIFICATION.show("GrimNoSlow", "Resumed item use", NotificationType.INFO);
        }
    }

    @Override
    public void onEnable() {
        tickCounter = 0;
        originalSlot = -1;

        if(debug.getValue()) {
            Leapfrog.NOTIFICATION.show("GrimNoSlow", "Module Enabled (" + mode.getValue() + ")", NotificationType.SUCCESS);
        }
    }

    @Override
    public void onDisable() {
        if(debug.getValue()) {
            Leapfrog.NOTIFICATION.show("GrimNoSlow", "Module Disabled", NotificationType.WARNING);
        }
    }
}