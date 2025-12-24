package dev.px.leapfrog.mixin.Entity;

import com.mojang.authlib.GameProfile;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Game.Chat.ChatSendEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerPushEvent;
import dev.px.leapfrog.Event.Player.NoSlow.PlayerSlowDownEvent;
import dev.px.leapfrog.Event.Player.PlayerCancelInventoryPortalEvent;
import dev.px.leapfrog.Event.Player.PlayerRespawnEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Player.NoSlow.PlayerUsingItemEvent;
import dev.px.leapfrog.Event.Player.PlayerUpdateEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Game.RotationManager;
import dev.px.leapfrog.Manager.Notification.NotificationRegisterManager;
import dev.px.leapfrog.Util.Interfaces.MixinHooks.IClientEntityPlayer;
import dev.px.leapfrog.mixin.Network.MixinClientPlayNetworkHandler;
import net.minecraft.block.Portal;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.JumpingMount;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static dev.px.leapfrog.Util.Global.mc;

@Mixin(ClientPlayerEntity.class)
public abstract class MixinClientPlayerEntity extends AbstractClientPlayerEntity implements IClientEntityPlayer {

    @Shadow private float mountJumpStrength;

    @Shadow protected int ticksLeftToDoubleTapSprint;

    @Shadow @Final protected MinecraftClient client;

    @Shadow protected abstract void tickNausea(boolean fromPortalEffect);

    @Shadow public abstract Portal.Effect getCurrentPortalEffect();

    @Shadow public Input input;

    @Shadow protected abstract boolean isWalking();

    @Shadow public abstract boolean shouldSlowDown();

    @Shadow private int ticksToNextAutojump;

    @Shadow protected abstract void pushOutOfBlocks(double x, double z);

    @Shadow protected abstract boolean canStartSprinting();

    @Shadow protected abstract boolean canSprint();

    @Shadow @Final public ClientPlayNetworkHandler networkHandler;

    @Shadow private boolean falling;

    @Shadow private int underwaterVisibilityTicks;

    @Shadow protected abstract boolean isCamera();

    @Shadow @Nullable public abstract JumpingMount getJumpingMount();

    @Shadow private int field_3938;

    @Shadow protected abstract void startRidingJump();

    @Shadow public abstract float getMountJumpStrength();

    @Shadow private boolean inSneakingPose;

    @Shadow private float lastYaw;

    @Shadow private float lastPitch;

    @Shadow public abstract void init();

    @Shadow private boolean usingItem;

    @Shadow protected abstract void sendMovementPackets();

    @Shadow private boolean lastSneaking;

    @Shadow private double lastX;

    @Shadow private double lastBaseY;

    @Shadow private double lastZ;

    @Shadow private int ticksSinceLastPositionPacketSent;

    @Shadow private boolean lastOnGround;

    @Shadow private boolean autoJumpEnabled;

    @Shadow public float lastRenderPitch;

    @Shadow protected abstract void sendSprintingPacket();

    public MixinClientPlayerEntity(ClientWorld world, GameProfile profile) {
        super(world, profile);
    }

    @Inject(method = "requestRespawn", at = @At("HEAD"))
    public void onRequestRespawn(CallbackInfo ci) {
        DamageSource source = NotificationRegisterManager.DeathContext.consume();
        if (source == null) return;

        String message;

        Entity attacker = source.getAttacker();
        if (attacker instanceof PlayerEntity player) {
            message = player.getName().getString() + " killed you";
        } else if (attacker != null) {
            message = attacker.getType().getName().getString() + " killed you";
        } else {
            message = source.getType().msgId(); // fallback
        }

        if(Leapfrog.NOTIFICATION.getRegisterManager().onDeath.getValue()) {
            Leapfrog.NOTIFICATION.dropdown("Death", message, 5);
        }
    }

    @Inject(method = "tickNausea", at = @At("HEAD"), cancellable = true)
    public void onPortalEffect(boolean fromPortalEffect, CallbackInfo ci) {
        PlayerCancelInventoryPortalEvent event = new PlayerCancelInventoryPortalEvent();
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "sendMessage(Lnet/minecraft/text/Text;)V", at = @At("HEAD"), cancellable = true)
    public void onGlobalChat(Text message, CallbackInfo ci) {
        ChatSendEvent event = new ChatSendEvent(message, ChatSendEvent.SendType.CHAT);
        Leapfrog.EVENT_BUS.post(event);

        if(event.isCancelled()) {
            ci.cancel();
        }

    }

    @Inject(method = "pushOutOfBlocks", at = @At("HEAD"), cancellable = true)
    public void onPushOutOfBlocks(double x, double z, CallbackInfo ci) {
        PlayerPushEvent event = new PlayerPushEvent();
        Leapfrog.EVENT_BUS.post(event);

        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;tick()V", shift = At.Shift.BEFORE, ordinal = 0),
            cancellable = true)
    public void onTickHook(CallbackInfo ci) {
        PlayerTickEvent event = new PlayerTickEvent(Event.Stage.Pre);
        Leapfrog.EVENT_BUS.post(event);

        /**
         * @see RotationManager#onUpdate()
         */
        Leapfrog.ROTATION.onUpdate(); // I don't usually like to hard code stuff in like this but its necessary for this
    }

    @Inject(method = "tick", at = @At("RETURN"), cancellable = true)
    public void onTickPost(CallbackInfo ci) {
        PlayerTickEvent event = new PlayerTickEvent(Event.Stage.Post);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    // From Rise client -> We just replace movement packets with our own values
    @Inject(method = "sendMovementPackets", at = @At("HEAD"), cancellable = true)
    public void hookMovementPackets(CallbackInfo ci) {

        PlayerUpdateEvent updateEvent = new PlayerUpdateEvent(Event.Stage.Pre);
        Leapfrog.EVENT_BUS.post(updateEvent);

        PlayerMotionEvent event = new PlayerMotionEvent(mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.player.getYaw(), mc.player.getPitch(), mc.player.isOnGround(), Event.Stage.Pre);
        Leapfrog.EVENT_BUS.post(event);

        double x = event.getX();
        double y = event.getY();
        double z = event.getZ();
        float yaw = event.getYaw();
        float pitch = event.getPitch();
        boolean ground = event.isOnGround();

        if(event.isCancelled()) {
            ci.cancel();

            this.sendSprintingPacket();
            boolean bl = this.isSneaking();
            if (bl != this.lastSneaking) {
                ClientCommandC2SPacket.Mode mode = bl ? ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY : ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY;
                this.networkHandler.sendPacket(new ClientCommandC2SPacket(this, mode));
                this.lastSneaking = bl;
            }

            if (this.isCamera()) {
                double d = x - this.lastX;
                double e = y - this.lastBaseY;
                double f = z - this.lastZ;
                double g = (double)(yaw - this.lastYaw);
                double h = (double)(pitch - this.lastPitch);
                ++this.ticksSinceLastPositionPacketSent;
                boolean bl2 = MathHelper.squaredMagnitude(d, e, f) > MathHelper.square(2.0E-4) || this.ticksSinceLastPositionPacketSent >= 20;
                boolean bl3 = g != 0.0 || h != 0.0;
                if (this.hasVehicle()) {
                    Vec3d vec3d = this.getVelocity();
                    this.networkHandler.sendPacket(new PlayerMoveC2SPacket.Full(vec3d.x, -999.0, vec3d.z, this.getYaw(), this.getPitch(), ground));
                    bl2 = false;
                } else if (bl2 && bl3) {
                    this.networkHandler.sendPacket(new PlayerMoveC2SPacket.Full(x, y, z, yaw, pitch, ground));
                } else if (bl2) {
                    this.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, ground));
                } else if (bl3) {
                    this.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(yaw, pitch, ground));
                } else if (this.lastOnGround != this.isOnGround()) {
                    this.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(ground));
                }

                if (bl2) {
                    this.lastX = x;
                    this.lastBaseY = y;
                    this.lastZ = z;
                    this.ticksSinceLastPositionPacketSent = 0;
                }

                if (bl3) {
                    this.lastYaw = yaw;
                    this.lastPitch = pitch;
                }

                this.lastOnGround = ground;
                this.autoJumpEnabled = (Boolean)this.client.options.getAutoJump().getValue();
            }
        }

        PlayerMotionEvent event2 = new PlayerMotionEvent(mc.player.getX(), mc.player.getY(),
                mc.player.getZ(), mc.player.getYaw(), mc.player.getPitch(), mc.player.isOnGround(), Event.Stage.Post);
        Leapfrog.EVENT_BUS.post(event2);

        Leapfrog.EVENT_BUS.post(new PlayerUpdateEvent(Event.Stage.Post));
    }

    @Inject(method = "tickMovement", at = @At("HEAD"), cancellable = true)
    public void onLivingUpdate(CallbackInfo ci) {
        ci.cancel();
        this.onLivingUpdateModified();
    }

    public void onLivingUpdateModified() {
        if (this.ticksLeftToDoubleTapSprint > 0) {
            --this.ticksLeftToDoubleTapSprint;
        }

        if (!(this.client.currentScreen instanceof DownloadingTerrainScreen)) {
            this.tickNausea(this.getCurrentPortalEffect() == Portal.Effect.CONFUSION);
            this.tickPortalCooldown();
        }

        boolean bl = this.input.jumping;
        boolean bl2 = this.input.sneaking;
        boolean bl3 = this.isWalking();
        PlayerAbilities playerAbilities = this.getAbilities();
        this.inSneakingPose = !playerAbilities.flying && !this.isSwimming() && !this.hasVehicle() && this.canChangeIntoPose(EntityPose.CROUCHING) && (this.isSneaking() || !this.isSleeping() && !this.canChangeIntoPose(EntityPose.STANDING));
        float f = (float)this.getAttributeValue(EntityAttributes.PLAYER_SNEAKING_SPEED);
        this.input.tick(this.shouldSlowDown(), f);
        this.client.getTutorialManager().onMovement(this.input);

        PlayerUsingItemEvent event1 = new PlayerUsingItemEvent();
        Leapfrog.EVENT_BUS.post(event1);
        if(event1.isCancelled()) {
            this.usingItem = false;
        }

        PlayerSlowDownEvent event = new PlayerSlowDownEvent(0.2F, 0.2F);
        Leapfrog.EVENT_BUS.post(event);

        // TODO: Check if this breaks the game lmao
        if(!event.isCancelled()) {
            if (this.isUsingItem() && !this.hasVehicle()) {
                Input var10000 = this.input;
                var10000.movementSideways *= 0.2F;
                var10000 = this.input;
                var10000.movementForward *= 0.2F;
                this.ticksLeftToDoubleTapSprint = 0;
            }
        } else {
            if (this.isUsingItem() && !this.hasVehicle()) {
                Input var10000 = this.input;
                var10000.movementSideways *= event.getStrafeMultiplier();
                var10000 = this.input;
                var10000.movementForward *= event.getForwardMultiplier();
                this.ticksLeftToDoubleTapSprint = 0;
            }
        }

        boolean bl4 = false;
        if (this.ticksToNextAutojump > 0) {
            --this.ticksToNextAutojump;
            bl4 = true;
            this.input.jumping = true;
        }

        if (!this.noClip) {
            this.pushOutOfBlocks(this.getX() - (double)this.getWidth() * 0.35, this.getZ() + (double)this.getWidth() * 0.35);
            this.pushOutOfBlocks(this.getX() - (double)this.getWidth() * 0.35, this.getZ() - (double)this.getWidth() * 0.35);
            this.pushOutOfBlocks(this.getX() + (double)this.getWidth() * 0.35, this.getZ() - (double)this.getWidth() * 0.35);
            this.pushOutOfBlocks(this.getX() + (double)this.getWidth() * 0.35, this.getZ() + (double)this.getWidth() * 0.35);
        }

        if (bl2) {
            this.ticksLeftToDoubleTapSprint = 0;
        }

        boolean bl5 = this.canStartSprinting();
        boolean bl6 = this.hasVehicle() ? this.getVehicle().isOnGround() : this.isOnGround();
        boolean bl7 = !bl2 && !bl3;
        if ((bl6 || this.isSubmergedInWater()) && bl7 && bl5) {
            if (this.ticksLeftToDoubleTapSprint <= 0 && !this.client.options.sprintKey.isPressed()) {
                this.ticksLeftToDoubleTapSprint = 7;
            } else {
                this.setSprinting(true);
            }
        }

        if ((!this.isTouchingWater() || this.isSubmergedInWater()) && bl5 && this.client.options.sprintKey.isPressed()) {
            this.setSprinting(true);
        }

        if (this.isSprinting()) {
            boolean bl8 = !this.input.hasForwardMovement() || !this.canSprint();
            boolean bl9 = bl8 || this.horizontalCollision && !this.collidedSoftly || this.isTouchingWater() && !this.isSubmergedInWater();
            if (this.isSwimming()) {
                if (!this.isOnGround() && !this.input.sneaking && bl8 || !this.isTouchingWater()) {
                    this.setSprinting(false);
                }
            } else if (bl9) {
                this.setSprinting(false);
            }
        }

        boolean bl8 = false;
        if (playerAbilities.allowFlying) {
            if (this.client.interactionManager.isFlyingLocked()) {
                if (!playerAbilities.flying) {
                    playerAbilities.flying = true;
                    bl8 = true;
                    this.sendAbilitiesUpdate();
                }
            } else if (!bl && this.input.jumping && !bl4) {
                if (this.abilityResyncCountdown == 0) {
                    this.abilityResyncCountdown = 7;
                } else if (!this.isSwimming()) {
                    playerAbilities.flying = !playerAbilities.flying;
                    if (playerAbilities.flying && this.isOnGround()) {
                        this.jump();
                    }

                    bl8 = true;
                    this.sendAbilitiesUpdate();
                    this.abilityResyncCountdown = 0;
                }
            }
        }

        if (this.input.jumping && !bl8 && !bl && !playerAbilities.flying && !this.hasVehicle() && !this.isClimbing()) {
            ItemStack itemStack = this.getEquippedStack(EquipmentSlot.CHEST);
            if (itemStack.isOf(Items.ELYTRA) && ElytraItem.isUsable(itemStack) && this.checkFallFlying()) {
                this.networkHandler.sendPacket(new ClientCommandC2SPacket(this, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
            }
        }

        this.falling = this.isFallFlying();
        if (this.isTouchingWater() && this.input.sneaking && this.shouldSwimInFluids()) {
            this.knockDownwards();
        }

        if (this.isSubmergedIn(FluidTags.WATER)) {
            int i = this.isSpectator() ? 10 : 1;
            this.underwaterVisibilityTicks = MathHelper.clamp(this.underwaterVisibilityTicks + i, 0, 600);
        } else if (this.underwaterVisibilityTicks > 0) {
            this.isSubmergedIn(FluidTags.WATER);
            this.underwaterVisibilityTicks = MathHelper.clamp(this.underwaterVisibilityTicks - 10, 0, 600);
        }

        if (playerAbilities.flying && this.isCamera()) {
            int i = 0;
            if (this.input.sneaking) {
                --i;
            }

            if (this.input.jumping) {
                ++i;
            }

            if (i != 0) {
                this.setVelocity(this.getVelocity().add((double)0.0F, (double)((float)i * playerAbilities.getFlySpeed() * 3.0F), (double)0.0F));
            }
        }

        JumpingMount jumpingMount = this.getJumpingMount();
        if (jumpingMount != null && jumpingMount.getJumpCooldown() == 0) {
            if (this.field_3938 < 0) {
                ++this.field_3938;
                if (this.field_3938 == 0) {
                    this.mountJumpStrength = 0.0F;
                }
            }

            if (bl && !this.input.jumping) {
                this.field_3938 = -10;
                jumpingMount.setJumpStrength(MathHelper.floor(this.getMountJumpStrength() * 100.0F));
                this.startRidingJump();
            } else if (!bl && this.input.jumping) {
                this.field_3938 = 0;
                this.mountJumpStrength = 0.0F;
            } else if (bl) {
                ++this.field_3938;
                if (this.field_3938 < 10) {
                    this.mountJumpStrength = (float)this.field_3938 * 0.1F;
                } else {
                    this.mountJumpStrength = 0.8F + 2.0F / (float)(this.field_3938 - 9) * 0.1F;
                }
            }
        } else {
            this.mountJumpStrength = 0.0F;
        }

        super.tickMovement();
        if (this.isOnGround() && playerAbilities.flying && !this.client.interactionManager.isFlyingLocked()) {
            playerAbilities.flying = false;
            this.sendAbilitiesUpdate();
        }

    }

    @Override
    public float getLastSpoofedYaw() {
        return this.lastYaw;
    }

    @Override
    public float getLastSpoofedPitch() {
        return this.lastPitch;
    }
}
