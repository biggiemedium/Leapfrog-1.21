package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.PlayerMoveEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.mixin.Accessor.IMixinLivingEntity;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.math.MathHelper;

/**
 * ElytraRecast module - enhances elytra flight with various features
 * Based on the exploit: https://github.com/InLieuOfLuna/elytra-recast
 */
@Module.ModuleInterface(name = "Elytra Recast", type = Type.Movement)
public class ElytraRecast extends Module {

    /**
     * Exploit mode selection for elytra flight enhancement
     */
    private final ModeSetting exploitMode = new ModeSetting("Exploit", this)
            .add(new SubMode("None"))
            .add(new SubMode("Strict"))
            .add(new SubMode("Strong"))
            .setDefault("None");

    /**
     * Setting to enable automatic pitch adjustment
     */
    private final BooleanSetting changePitch = new BooleanSetting("ChangePitch", this, true);

    /**
     * Value for automatic pitch adjustment
     */
    private final NumberSetting pitchValue = new NumberSetting("PitchValue", this, 55.0f, -90.0f, 90.0f, 2, () -> !changePitch.getValue());

    /**
     * Setting to enable automatic forward movement
     */
    private final BooleanSetting autoWalk = new BooleanSetting("AutoWalk", this, true);

    /**
     * Setting to enable automatic jumping
     */
    private final BooleanSetting autoJump = new BooleanSetting("AutoJump", this, true);

    /**
     * Setting to allow use of broken elytras
     */
    private final BooleanSetting allowBroken = new BooleanSetting("AllowBroken", this, true);

    /**
     * Previous client pitch before modification
     */
    private float prevClientPitch;

    /**
     * Previous client yaw before modification
     */
    private float prevClientYaw;

    /**
     * Jitter value for movement exploitation
     */
    private float jitter;

    /**
     * Time when module was initialized
     */
    private long initTime;

    /**
     * Constructor for the ElytraRecast module
     */
    public ElytraRecast() {
        this.initTime = System.currentTimeMillis();
    }

    /**
     * Handles player motion events for pitch/yaw modifications
     */
    @Subscribe
    public void onPlayerMotion(PlayerMotionEvent event) {
        if (mc.player == null) return;

        if (changePitch.getValue()) {
            prevClientPitch = mc.player.getPitch();
            prevClientYaw = mc.player.getYaw();

            mc.player.setPitch(pitchValue.getValue().floatValue());

            if(exploitMode.getValue().getName().equalsIgnoreCase("Strict")) {
                mc.player.setYaw(mc.player.getYaw() + jitter);
            } else if(exploitMode.getValue().getName().equalsIgnoreCase("Strong")) {
                mc.player.setPitch(pitchValue.getValue().floatValue() - Math.abs(jitter / 2.0f));
            }
        }
    }

    /**
     * Handles player movement events for pitch/yaw resetting
     */
    @Subscribe
    public void onPlayerMove(PlayerMoveEvent event) {
        if (mc.player == null) return;

        if (changePitch.getValue()) {
            mc.player.setPitch(prevClientPitch);

            if (exploitMode.getValue().equals("Strict")) {
                mc.player.setYaw(prevClientYaw);
            }
        }
    }

    /**
     * Handles player tick updates for main functionality
     */
    @Subscribe
    public void onPlayerTick(PlayerTickEvent event) {
        if (mc.player == null) return;

        if (autoJump.getValue()) {
            mc.options.jumpKey.setPressed(true);
        }

        if (autoWalk.getValue()) {
            mc.options.forwardKey.setPressed(true);
        }

        if (!mc.player.isFallFlying() && mc.player.fallDistance > 0 && checkElytra() && !mc.player.isFallFlying()) {
            castElytra();
        }

        jitter = (20 * MathHelper.sin((System.currentTimeMillis() - initTime) / 50.0f));

        try {
            ((IMixinLivingEntity) mc.player).setLastJumpCooldown(0);
        } catch (Exception ignored) {
            // Silently fail if the reflection fails
        }
    }

    /**
     * Resets key states when module is disabled
     */
    @Override
    public void onDisable() {
        if (mc.player == null) return;

        if (!InputUtil.isKeyPressed(mc.getWindow().getHandle(), mc.options.forwardKey.getDefaultKey().getCode())) {
            mc.options.forwardKey.setPressed(false);
        }

        if (!InputUtil.isKeyPressed(mc.getWindow().getHandle(), mc.options.jumpKey.getDefaultKey().getCode())) {
            mc.options.jumpKey.setPressed(false);
        }
    }

    /**
     * Attempts to cast (activate) elytra flight
     * @return true if elytra cast was successful
     */
    public boolean castElytra() {
        if (checkElytra() && checkConditions()) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
            return true;
        }
        return false;
    }

    /**
     * Checks if player has a valid elytra equipped
     * @return true if player has a usable elytra
     */
    private boolean checkElytra() {
        if (mc.player.input.jumping && !mc.player.getAbilities().flying && !mc.player.hasVehicle() && !mc.player.isClimbing()) {
            ItemStack chestItem = mc.player.getEquippedStack(EquipmentSlot.CHEST);
            return chestItem.isOf(Items.ELYTRA) && (ElytraItem.isUsable(chestItem) || allowBroken.getValue());
        }
        return false;
    }

    /**
     * Checks additional conditions for elytra activation
     * @return true if conditions are met for elytra activation
     */
    private boolean checkConditions() {
        if (!mc.player.isTouchingWater() && !mc.player.hasStatusEffect(StatusEffects.LEVITATION)) {
            ItemStack chestItem = mc.player.getEquippedStack(EquipmentSlot.CHEST);
            if (chestItem.isOf(Items.ELYTRA) && (ElytraItem.isUsable(chestItem) || allowBroken.getValue())) {
                mc.player.startFallFlying();
                return true;
            }
        }
        return false;
    }

    /**
     * Module initialization - records the start time
     */
    @Override
    public void onEnable() {
        initTime = System.currentTimeMillis();
    }
}