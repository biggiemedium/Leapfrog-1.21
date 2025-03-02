package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.authlib.GameProfile;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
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
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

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
    private static final int TOTEM_COOLDOWN = 30; // ticks

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onEnable() {
        if (mc.player != null && mc.world != null) {
            GameProfile profile = new GameProfile(UUID.fromString("66123666-6666-6666-6666-666666666600"), name.getValue());
            fakePlayer = new OtherClientPlayerEntity(mc.world, profile);
            fakePlayer.copyPositionAndRotation(mc.player);

            // Set custom name with color
            Text displayName = Text.literal(name.getValue()).formatted(Formatting.GOLD);
            fakePlayer.setCustomName(displayName);
            fakePlayer.setCustomNameVisible(true);

            // Set health
            fakePlayer.setHealth(20.0f);

            // Equip armor and totem
            equipArmor(fakePlayer);
            equipTotem(fakePlayer);

            mc.world.addEntity(fakePlayer);

            // Reset totem pop state
            hasPoppedTotem = false;
            lastTotemPopTime = 0;
        }
    }

    @Override
    public void onDisable() {
        if (fakePlayer != null && !fakePlayer.isDead()) {
            fakePlayer.kill();
            fakePlayer = null;
            mc.world.removeEntity(fakePlayer.getId(), Entity.RemovalReason.DISCARDED);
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

        // Equip the armor
        player.equipStack(EquipmentSlot.HEAD, helmet);
        player.equipStack(EquipmentSlot.CHEST, chestplate);
        player.equipStack(EquipmentSlot.LEGS, leggings);
        player.equipStack(EquipmentSlot.FEET, boots);

        // Add sword to mainhand
        ItemStack sword = useNetherite.getValue() ?
                new ItemStack(Items.NETHERITE_SWORD) :
                new ItemStack(Items.DIAMOND_SWORD);

        player.equipStack(EquipmentSlot.MAINHAND, sword);
    }

    private void equipTotem(PlayerEntity player) {
        ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING);
        player.getInventory().offHand.set(0, totem);
    }

    private void handleTotemPop() {
        if (fakePlayer != null && respectTotemPops.getValue() && !hasPoppedTotem &&
                fakePlayer.getHealth() <= 0.5f) {

            // Set totem pop state
            hasPoppedTotem = true;
            lastTotemPopTime = mc.world.getTime();

            // Restore health
            fakePlayer.setHealth(1.0f);

            // Play totem animation and sound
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

            // Play totem sound
            mc.world.playSound(
                    fakePlayer.getX(),
                    fakePlayer.getY(),
                    fakePlayer.getZ(),
                    SoundEvents.ITEM_TOTEM_USE,
                    SoundCategory.PLAYERS,
                    1.0F, 1.0F,
                    false
            );

            // Replace the used totem
            fakePlayer.getInventory().offHand.set(0, ItemStack.EMPTY);
        }
    }

    @Subscribe
    public void onUpdate(PlayerTickEvent event) {
        if (fakePlayer != null) {
            // Check if the fake player is dead
            if (fakePlayer.getHealth() <= 0) {
                // Handle totem pop if enabled
                if (respectTotemPops.getValue() && !hasPoppedTotem) {
                    handleTotemPop();
                } else {
                    // Kill the fake player if no totem or totem already popped
                    fakePlayer.kill();
                    fakePlayer = null;
                }
            }

            // Reset totem pop state after cooldown
            if (hasPoppedTotem && mc.world.getTime() > lastTotemPopTime + TOTEM_COOLDOWN) {
                hasPoppedTotem = false;
                // Re-equip totem
                equipTotem(fakePlayer);
            }
        }
    }
}