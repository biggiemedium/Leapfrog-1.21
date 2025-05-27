package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.authlib.GameProfile;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.StringSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

import java.util.UUID;

@Module.ModuleInterface(name = "Fake Player", description = "Creates an enhanced fake player", type = Type.Visual)
@Environment(EnvType.CLIENT)
public class FakePlayer extends Module {

    private OtherClientPlayerEntity fakePlayer;
    private StringSetting name = new StringSetting("Name", this, "Barnaby");
    private BooleanSetting useNetherite = new BooleanSetting("Netherite Armor", this, true);
    private BooleanSetting invincible = new BooleanSetting("Invincible", this, true);
    private BooleanSetting infiniteTotems = new BooleanSetting("Infinite Totems", this, true);
    private BooleanSetting respectTotemPops = new BooleanSetting("Totem Pop Effect", this, false);
    private BooleanSetting copyRotation = new BooleanSetting("Copy Rotation", this, true);
    private BooleanSetting copyPosition = new BooleanSetting("Copy Position", this, false);
    private ModeSetting heldItem = new ModeSetting("Held Item", this)
            .add(new SubMode("Enchanted Gapple"), new SubMode("Regular Gapple"), new SubMode("End Crystal"),
                    new SubMode("Sword"), new SubMode("Bow"), new SubMode("Crossbow"), new SubMode("Shield"),
                    new SubMode("Chorus Fruit"))
            .setDefault("Enchanted Gapple");
    private NumberSetting rotationSpeed = new NumberSetting("Rotation Speed", this, 1.0, 0.1, 5.0, 0.1);

    private boolean hasPoppedTotem = false;
    private long lastTotemPopTime = 0;
    private static final int TOTEM_COOLDOWN = 20;
    private static final int GAPPLE_EAT_DURATION = 32;
    private int eatingTicks = 0;
    private ItemStack previousMainHandItem;
    private boolean isEatingGapple = false;
    private float targetYaw = 0.0f;
    private float targetPitch = 0.0f;
    private int tickCounter = 0;

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public OtherClientPlayerEntity getFakePlayer() {
        return fakePlayer;
    }

    @Override
    public void onEnable() {
        if (mc.player != null && mc.world != null) {
            GameProfile profile = new GameProfile(UUID.fromString("66123666-6666-6666-6666-666666666600"), name.getValue());
            fakePlayer = new OtherClientPlayerEntity(mc.world, profile);

            if (copyPosition.getValue()) {
                fakePlayer.copyPositionAndRotation(mc.player);
            } else {
                fakePlayer.setPosition(mc.player.getX(), mc.player.getY(), mc.player.getZ());
                fakePlayer.setYaw(mc.player.getYaw());
                fakePlayer.setPitch(mc.player.getPitch());
            }

            Text displayName = Text.literal(name.getValue()).formatted(Formatting.GOLD);
            fakePlayer.setCustomName(displayName);
            fakePlayer.setCustomNameVisible(true);

            fakePlayer.setHealth(20.0f);

            equipArmor(fakePlayer);
            equipTotem(fakePlayer);
            equipHeldItem(fakePlayer);

            mc.world.addEntity(fakePlayer);

            hasPoppedTotem = false;
            lastTotemPopTime = 0;
            isEatingGapple = false;
            eatingTicks = 0;
            targetYaw = mc.player.getYaw();
            targetPitch = mc.player.getPitch();
            tickCounter = 0;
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

    /**
     * Equips the fake player with enchanted armor
     */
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

        addArmorEnchantments(helmet);
        addArmorEnchantments(chestplate);
        addArmorEnchantments(leggings);
        addArmorEnchantments(boots);

        player.equipStack(EquipmentSlot.HEAD, helmet);
        player.equipStack(EquipmentSlot.CHEST, chestplate);
        player.equipStack(EquipmentSlot.LEGS, leggings);
        player.equipStack(EquipmentSlot.FEET, boots);
    }

    /**
     * Adds enchantments to armor pieces
     */
    private void addArmorEnchantments(ItemStack armor) {
        armor.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.PROTECTION).get(), 4);
        armor.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.UNBREAKING).get(), 3);
        armor.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.MENDING).get(), 1);

        if (armor.getItem() == Items.DIAMOND_HELMET || armor.getItem() == Items.NETHERITE_HELMET) {
            armor.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.RESPIRATION).get(), 3);
            armor.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.AQUA_AFFINITY).get(), 1);
        } else if (armor.getItem() == Items.DIAMOND_BOOTS || armor.getItem() == Items.NETHERITE_BOOTS) {
            armor.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.FEATHER_FALLING).get(), 4);
            armor.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.DEPTH_STRIDER).get(), 3);
            armor.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.SOUL_SPEED).get(), 3);
        }
    }

    /**
     * Equips the selected held item
     */
    private void equipHeldItem(PlayerEntity player) {
        ItemStack itemStack;
        String selectedItem = heldItem.getValue().getName();

        switch (selectedItem) {
            case "Sword" -> {
                itemStack = useNetherite.getValue() ?
                        new ItemStack(Items.NETHERITE_SWORD) :
                        new ItemStack(Items.DIAMOND_SWORD);

                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.SHARPNESS).get(), 5);
                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.UNBREAKING).get(), 3);
                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.MENDING).get(), 1);
                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.SWEEPING_EDGE).get(), 3);
                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.LOOTING).get(), 3);
            }
            case "Bow" -> {
                itemStack = new ItemStack(Items.BOW);
                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.POWER).get(), 5);
                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.PUNCH).get(), 2);
                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.FLAME).get(), 1);
                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.INFINITY).get(), 1);
                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.UNBREAKING).get(), 3);
            }
            case "Crossbow" -> {
                itemStack = new ItemStack(Items.CROSSBOW);
                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.QUICK_CHARGE).get(), 3);
                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.MULTISHOT).get(), 1);
                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.PIERCING).get(), 4);
                itemStack.addEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.UNBREAKING).get(), 3);
            }
            case "Enchanted Gapple" -> itemStack = new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 64);
            case "Regular Gapple" -> itemStack = new ItemStack(Items.GOLDEN_APPLE, 64);
            case "End Crystal" -> itemStack = new ItemStack(Items.END_CRYSTAL, 64);
            case "Shield" -> itemStack = new ItemStack(Items.SHIELD);
            case "Chorus Fruit" -> itemStack = new ItemStack(Items.CHORUS_FRUIT, 64);
            default -> itemStack = new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 64);
        }

        player.equipStack(EquipmentSlot.MAINHAND, itemStack);
        previousMainHandItem = itemStack.copy();
    }

    /**
     * Equips infinite totems
     */
    private void equipTotem(PlayerEntity player) {
        ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING, infiniteTotems.getValue() ? 64 : 1);
        player.getInventory().offHand.set(0, totem);
    }

    /**
     * Updates rotation to match the real player or target
     */
    private void updateRotation() {
        if (fakePlayer == null || mc.player == null || !copyRotation.getValue()) return;

        targetYaw = mc.player.getYaw();
        targetPitch = mc.player.getPitch();

        float speed = rotationSpeed.getValue().floatValue();

        float yawDiff = MathHelper.wrapDegrees(targetYaw - fakePlayer.getYaw());
        float pitchDiff = targetPitch - fakePlayer.getPitch();

        float newYaw = fakePlayer.getYaw() + yawDiff * speed * 0.1f;
        float newPitch = fakePlayer.getPitch() + pitchDiff * speed * 0.1f;

        fakePlayer.setYaw(newYaw);
        fakePlayer.setPitch(MathHelper.clamp(newPitch, -90.0f, 90.0f));
        fakePlayer.headYaw = newYaw;
        fakePlayer.bodyYaw = newYaw;
        fakePlayer.prevYaw = newYaw;
        fakePlayer.prevPitch = newPitch;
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
            if (invincible.getValue()) {
                fakePlayer.setHealth(20.0f);
            } else {
                fakePlayer.setHealth(1.0f);
            }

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

            if (!infiniteTotems.getValue()) {
                ItemStack offhandItem = fakePlayer.getInventory().offHand.get(0);
                if (offhandItem.getCount() > 1) {
                    offhandItem.setCount(offhandItem.getCount() - 1);
                } else {
                    fakePlayer.getInventory().offHand.set(0, ItemStack.EMPTY);
                }
            }

            hasPoppedTotem = true;
            lastTotemPopTime = mc.world.getTime();

            if (!invincible.getValue()) {
                startEatingGapple();
            }
        }
    }

    /**
     * Damages the fake player by reducing their health (if not invincible)
     */
    private void damageFakePlayer(float amount) {
        if (fakePlayer == null || mc.world == null || invincible.getValue()) return;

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
            tickCounter++;

            if (invincible.getValue() && fakePlayer.getHealth() < 20.0f) {
                fakePlayer.setHealth(20.0f);
            }

            if (!invincible.getValue() && fakePlayer.getHealth() <= 0) {
                int entityId = fakePlayer.getId();
                fakePlayer.kill();
                mc.world.removeEntity(entityId, Entity.RemovalReason.KILLED);
                fakePlayer = null;
                return;
            }

            updateRotation();

            if (copyPosition.getValue() && mc.player != null) {
                fakePlayer.setPosition(mc.player.getX(), mc.player.getY(), mc.player.getZ());
            }

            if (hasPoppedTotem && mc.world.getTime() > lastTotemPopTime + TOTEM_COOLDOWN) {
                hasPoppedTotem = false;
                if (infiniteTotems.getValue()) {
                    equipTotem(fakePlayer);
                }
            }

            if (tickCounter % 10 == 0) {
                ItemStack currentMainHand = fakePlayer.getMainHandStack();
                String selectedItem = heldItem.getValue().getName();

                if (!isEatingGapple && (currentMainHand.isEmpty() || shouldUpdateItem(currentMainHand, selectedItem))) {
                    equipHeldItem(fakePlayer);
                }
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

                    fakePlayer.stopUsingItem();
                    equipHeldItem(fakePlayer);

                    if (!invincible.getValue()) {
                        fakePlayer.setHealth(Math.min(20.0f, fakePlayer.getHealth() + 8.0f));
                    }
                }
            }
        }
    }

    /**
     * Checks if the held item needs to be updated
     */
    private boolean shouldUpdateItem(ItemStack currentItem, String selectedItem) {
        return switch (selectedItem) {
            case "Sword" -> !isSword(currentItem.getItem());
            case "Bow" -> currentItem.getItem() != Items.BOW;
            case "Crossbow" -> currentItem.getItem() != Items.CROSSBOW;
            case "Enchanted Gapple" -> currentItem.getItem() != Items.ENCHANTED_GOLDEN_APPLE;
            case "Regular Gapple" -> currentItem.getItem() != Items.GOLDEN_APPLE;
            case "End Crystal" -> currentItem.getItem() != Items.END_CRYSTAL;
            case "Shield" -> currentItem.getItem() != Items.SHIELD;
            case "Chorus Fruit" -> currentItem.getItem() != Items.CHORUS_FRUIT;
            default -> true;
        };
    }

    /**
     * Checks if an item is a sword
     */
    private boolean isSword(net.minecraft.item.Item item) {
        return item == Items.WOODEN_SWORD || item == Items.STONE_SWORD ||
                item == Items.IRON_SWORD || item == Items.GOLDEN_SWORD ||
                item == Items.DIAMOND_SWORD || item == Items.NETHERITE_SWORD;
    }

    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        this.toggle();
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        this.toggle();
    }
}