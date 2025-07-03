package dev.px.leapfrog.Module.Impl.Movement.elyraFly;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerRecastEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.ElytraFly;
import dev.px.leapfrog.Module.Impl.Visual.FreeLook;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;

public class ElytraBounce extends Mode<ElytraFly> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public ElytraBounce(String name, ElytraFly parent) {
        super(name, parent);
    }

    private BooleanSetting restart = new BooleanSetting("Restart", this, true);
    private NumberSetting restartDelay = new NumberSetting("Restart Delay", this, 7, 0, 20, 0);
    private BooleanSetting sprint = new BooleanSetting("Sprint", this, false);
    private BooleanSetting autoJump = new BooleanSetting("Auto Jump", this, true);
    private ModeSetting yawLockMode = new ModeSetting("Yaw Mode", this)
            .add(new SubMode("None"), new SubMode("Smart"), new SubMode("Simple"))
            .setDefault("None");
    private NumberSetting yaw = new NumberSetting("Yaw", this, 0, 0, 360, 0, () -> !yawLockMode.getValue().getName().equalsIgnoreCase("Simple"));
    private BooleanSetting lockPitch = new BooleanSetting("Lock Pitch", this, false);
    private NumberSetting pitch = new NumberSetting("Yaw", this, 85, 0, 90, 0, () -> !lockPitch.getValue());


    private boolean rubberbanded = false;

    private int tickDelay = restartDelay.getValue().intValue();
    private double prevFov;
    private boolean freeLook = false;

    @Override
    public void onEnable() {
        prevFov = mc.options.getFovEffectScale().getValue();
    }

    @Override
    public void onDisable() {
        rubberbanded = false;
        if (prevFov != 0 && !sprint.getValue()) {
            mc.options.getFovEffectScale().setValue(prevFov);
        }

        if(this.freeLook && Leapfrog.MODULE.isModuleToggled(FreeLook.class)) {
            Leapfrog.MODULE.getModule(FreeLook.class).setToggled(false);
        }
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if (mc.options.jumpKey.isPressed() && !mc.player.isFallFlying()) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
        }

        if(event.getStage() == Event.Stage.Pre) {
            if (checkConditions(mc.player) && sprint.getValue()) {
                mc.player.setSprinting(true);
            }
        }

        // For visuals
        if(!Leapfrog.MODULE.isModuleToggled(FreeLook.class)) {
            this.freeLook = true;
            Leapfrog.MODULE.getModule(FreeLook.class).setToggled(true);
        }

        if(checkConditions(mc.player)) {
            if (!rubberbanded) {
                if (prevFov != 0 && !sprint.getValue()) mc.options.getFovEffectScale().setValue(0.0); // This stops the FOV effects from constantly going on and off.
                if (autoJump.getValue()) {
                    setPressed(mc.options.jumpKey, true);
                }
                setPressed(mc.options.forwardKey, true);
                mc.player.setYaw(getYawDirection());
                if (lockPitch.getValue()) {
                    mc.player.setPitch(pitch.getValue().floatValue());
                }
            }

            if (!sprint.getValue()) {
                // Sprinting all the time (when not on ground) makes it rubberband on certain anticheats.
                if (mc.player.isFallFlying()) {
                    mc.player.setSprinting(mc.player.isOnGround());
                }
                else mc.player.setSprinting(true);
            }

            // Rubberbanding
            if (rubberbanded && restart.getValue()) {
                if (tickDelay > 0) {
                    tickDelay--;
                } else {
                    mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
                    rubberbanded = false;
                    tickDelay = restartDelay.getValue().intValue();
                }
            }
        }
    }

    @Subscribe
    public void onPacket(PacketReceiveEvent event) {
        if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            rubberbanded = true;
            mc.player.stopFallFlying();
        }
    }

    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if (event.getPacket() instanceof ClientCommandC2SPacket && ((ClientCommandC2SPacket) event.getPacket()).getMode().equals(ClientCommandC2SPacket.Mode.START_FALL_FLYING) && !sprint.getValue()) {
            mc.player.setSprinting(true);
        }
    }

    @Subscribe
    public void onRecast(PlayerRecastEvent event) {
        event.cancel();
        event.setOverrideFallFlying(recastElytra(mc.player));
    }

    public static boolean recastElytra(ClientPlayerEntity player) {
        if (checkConditions(player) && ignoreGround(player)) {
            player.networkHandler.sendPacket(new ClientCommandC2SPacket(player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
            return true;
        } else return false;
    }

    private static boolean ignoreGround(ClientPlayerEntity player) {
        if (!player.isTouchingWater() && !player.hasStatusEffect(StatusEffects.LEVITATION)) {
            ItemStack itemStack = player.getEquippedStack(EquipmentSlot.CHEST);
            if (itemStack.getItem() instanceof ElytraItem) {
                player.startFallFlying();
                return true;
            } else return false;
        } else return false;
    }
    private void unpress() {
        setPressed(mc.options.forwardKey, false);
        if (autoJump.getValue()) {
            setPressed(mc.options.jumpKey, false);
        }
    }

    private void setPressed(KeyBinding key, boolean pressed) {
        key.setPressed(pressed);
        //Input.setPressed(key, pressed);
    }

    public static boolean checkConditions(ClientPlayerEntity player) {
        ItemStack itemStack = player.getEquippedStack(EquipmentSlot.CHEST);
        return (!player.getAbilities().flying && !player.hasVehicle() && !player.isClimbing() && itemStack.getItem() instanceof ElytraItem);
    }

    private float getYawDirection() {
        if(this.yawLockMode.getValue().getName().equalsIgnoreCase("None")) {
            return mc.player.getYaw();
        } else if(this.yawLockMode.getValue().getName().equalsIgnoreCase("Smart")) {
            return Math.round((mc.player.getYaw() + 1f) / 45f) * 45f;
        } else if(this.yawLockMode.getValue().getName().equalsIgnoreCase("Simple")) {
            return yaw.getValue().floatValue();
        }

        return mc.player.getYaw();
    }
}
