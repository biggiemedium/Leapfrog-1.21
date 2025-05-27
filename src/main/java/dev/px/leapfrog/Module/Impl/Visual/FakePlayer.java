package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.authlib.GameProfile;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.StringSetting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;

import java.util.UUID;

@Module.ModuleInterface(name = "Fake Player", description = "Creates fake player", type = Type.Visual)
@Environment(EnvType.CLIENT)
public class FakePlayer extends Module {

    private OtherClientPlayerEntity fakePlayer;
    private StringSetting name = new StringSetting("Name", this, "Barnaby");
    private BooleanSetting useNetherite = new BooleanSetting("Netherite Armor", this, true);
    private BooleanSetting respectTotemPops = new BooleanSetting("Totem Pop Effect", this, true);

    private boolean hasPoppedTotem = false;
    private long lastTotemPopTime = 0;
    private static final int TOTEM_COOLDOWN = 5;
    private static final int GAPPLE_EAT_DURATION = 32;
    private int eatingTicks = 0;
    private ItemStack previousMainHandItem;
    private boolean isEatingGapple = false;

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public OtherClientPlayerEntity getFakePlayer() {
        return fakePlayer;
    }

    @Override
    public void onEnable() {
        if (mc.player != null && mc.world != null) {
            GameProfile profile = new GameProfile(UUID.fromString("66123666-6666-6666-6666-666666666600"), name.getValue());
            fakePlayer = new OtherClientPlayerEntity(mc.world, profile);
            fakePlayer.copyPositionAndRotation(mc.player);

            Text displayName = Text.literal(name.getValue()).formatted(Formatting.GOLD);
            fakePlayer.setCustomName(displayName);
            fakePlayer.setCustomNameVisible(true);

            fakePlayer.setHealth(20.0f);

            equipArmor(fakePlayer);
            equipTotem(fakePlayer);

            ItemStack gapple = new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 64);
            fakePlayer.getInventory().setStack(0, gapple);

            mc.world.addEntity(fakePlayer);

            hasPoppedTotem = false;
            lastTotemPopTime = 0;
            isEatingGapple = false;
            eatingTicks = 0;
        }
    }

    @Override
    public void onDisable() {
        if (fakePlayer != null && !fakePlayer.isDead()) {
            int entityId = fakePlayer.getId();
            fakePlayer.kill();
            mc.world.removeEntity(entityId, Entity.RemovalReason.DISCARDED);
            fakePlayer = null;
        }
    }

    private void equipArmor(PlayerEntity player) {
        ItemStack helmet;
        ItemStack chestplate;
        ItemStack leggings;
        ItemStack boots;

        if (useNetherite.getValue()) {
            helmet = new ItemStack(Items.NETHERITE_HELMET);
            chestplate = new ItemStack(Items.NETHERITE_CHESTPLATE);
            leggings = new ItemStack(Items.NETHERITE_LEGGINGS);
            boots = new ItemStack(Items.NETHERITE_BOOTS);
        } else {
            helmet = new ItemStack(Items.DIAMOND_HELMET);
            chestplate = new ItemStack(Items.DIAMOND_CHESTPLATE);
            leggings = new ItemStack(Items.DIAMOND_LEGGINGS);
            boots = new ItemStack(Items.DIAMOND_BOOTS);
        }

        player.equipStack(EquipmentSlot.HEAD, helmet);
        player.equipStack(EquipmentSlot.CHEST, chestplate);
        player.equipStack(EquipmentSlot.LEGS, leggings);
        player.equipStack(EquipmentSlot.FEET, boots);

        ItemStack sword = useNetherite.getValue() ?
                new ItemStack(Items.NETHERITE_SWORD) :
                new ItemStack(Items.DIAMOND_SWORD);

        player.equipStack(EquipmentSlot.MAINHAND, sword);
        previousMainHandItem = sword.copy();
    }

    private void equipTotem(PlayerEntity player) {
        ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING);
        player.getInventory().offHand.set(0, totem);
    }

    /**
     * Makes the fake player start eating an enchanted golden apple
     */
    private void startEatingGapple() {
        if (fakePlayer == null) return;

        previousMainHandItem = fakePlayer.getMainHandStack().copy();

        ItemStack gapple = new ItemStack(Items.ENCHANTED_GOLDEN_APPLE);
        fakePlayer.equipStack(EquipmentSlot.MAINHAND, gapple);
        fakePlayer.setCurrentHand(Hand.MAIN_HAND);

        isEatingGapple = true;
        eatingTicks = 0;

        mc.world.playSound(
                fakePlayer.getX(),
                fakePlayer.getY(),
                fakePlayer.getZ(),
                SoundEvents.ITEM_HONEY_BOTTLE_DRINK,
                SoundCategory.PLAYERS,
                1.0F, 1.0F,
                false
        );
    }

    /**
     * Simulates a totem of undying pop effect for the fake player
     */
    private void playTotemPopEffect() {
        if (fakePlayer != null && mc.world != null) {
            fakePlayer.setHealth(1.0f);

            for (int i = 0; i < 30; i++) {
                double offsetX = mc.world.random.nextGaussian() * 0.2;
                double offsetY = mc.world.random.nextGaussian() * 0.2;
                double offsetZ = mc.world.random.nextGaussian() * 0.2;

                mc.world.addParticle(
                        ParticleTypes.TOTEM_OF_UNDYING,
                        fakePlayer.getX() + offsetX,
                        fakePlayer.getBodyY(0.5) + offsetY,
                        fakePlayer.getZ() + offsetZ,
                        0.0, 0.1, 0.0
                );
            }

            mc.world.playSound(
                    fakePlayer.getX(),
                    fakePlayer.getY(),
                    fakePlayer.getZ(),
                    SoundEvents.ITEM_TOTEM_USE,
                    SoundCategory.PLAYERS,
                    1.0F, 1.0F,
                    false
            );

            fakePlayer.getInventory().offHand.set(0, ItemStack.EMPTY);

            hasPoppedTotem = true;
            lastTotemPopTime = mc.world.getTime();

            startEatingGapple();
        }
    }

    /**
     * Damages the fake player by reducing their health
     * @param amount The amount of damage to apply
     */
    private void damageFakePlayer(float amount) {
        if (fakePlayer == null || mc.world == null) return;

        float newHealth = Math.max(0, fakePlayer.getHealth() - amount);
        fakePlayer.setHealth(newHealth);

        if (newHealth <= 2.0f && respectTotemPops.getValue() && !hasPoppedTotem) {
            ItemStack offhandItem = fakePlayer.getInventory().offHand.get(0);
            if (offhandItem.getItem() == Items.TOTEM_OF_UNDYING) {
                playTotemPopEffect();
            }
        }
    }

    @Subscribe
    public void onPacket(PacketReceiveEvent event) {
        if (mc.player == null || fakePlayer == null) return;

        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket packet) {
            if (packet.getEntityId() == mc.player.getId()) {
                float velocityMagnitude = (float) Math.sqrt(
                        Math.pow(packet.getVelocityX() / 8000.0, 2) +
                                Math.pow(packet.getVelocityY() / 8000.0, 2) +
                                Math.pow(packet.getVelocityZ() / 8000.0, 2)
                );

                if (velocityMagnitude > 0.1) {
                    float damage = velocityMagnitude * 4;
                    damageFakePlayer(damage);
                }
            }
        } else if (event.getPacket() instanceof ExplosionS2CPacket packet) {
            float explosionPower = (float) Math.sqrt(
                    Math.pow(packet.getPlayerVelocityX(), 2) +
                            Math.pow(packet.getPlayerVelocityY(), 2) +
                            Math.pow(packet.getPlayerVelocityZ(), 2)
            );

            if (explosionPower > 0) {
                float damage = explosionPower * 7;
                damageFakePlayer(damage);
            }
        }
    }

    @Subscribe
    public void onUpdate(PlayerTickEvent event) {
        if (fakePlayer != null && mc.world != null) {
            if (fakePlayer.getHealth() <= 0) {
                int entityId = fakePlayer.getId();
                fakePlayer.kill();
                mc.world.removeEntity(entityId, Entity.RemovalReason.KILLED);
                fakePlayer = null;
                return;
            }

            if (hasPoppedTotem && mc.world.getTime() > lastTotemPopTime + TOTEM_COOLDOWN) {
                hasPoppedTotem = false;
                equipTotem(fakePlayer);
            }

            if (isEatingGapple) {
                eatingTicks++;
                fakePlayer.setCurrentHand(Hand.MAIN_HAND);

                if (eatingTicks >= GAPPLE_EAT_DURATION) {
                    isEatingGapple = false;

                    mc.world.playSound(
                            fakePlayer.getX(),
                            fakePlayer.getY(),
                            fakePlayer.getZ(),
                            SoundEvents.ENTITY_PLAYER_BURP,
                            SoundCategory.PLAYERS,
                            0.5F,
                            mc.world.random.nextFloat() * 0.1F + 0.9F,
                            false
                    );

                    // Replace resetCurrentHand() with stopUsingItem() which is available in PlayerEntity
                    fakePlayer.stopUsingItem();
                    fakePlayer.equipStack(EquipmentSlot.MAINHAND, previousMainHandItem);
                    fakePlayer.setHealth(Math.min(20.0f, fakePlayer.getHealth() + 8.0f));
                }
            }
        }
    }

    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        this.toggle();
    }
}