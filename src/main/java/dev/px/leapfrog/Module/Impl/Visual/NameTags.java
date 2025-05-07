package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Event.Render.RenderNametagEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Release.Beta;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.ESP.AbstractESP;
import dev.px.leapfrog.Util.Render.ESP.Impl.EntityESP;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import dev.px.leapfrog.mixin.Accessor.IMixinItemRenderer;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.*;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Renders custom nametags with enhanced information for players
 *
 * @author Shoreline Client
 * @author ThunderHack Recode
 * @author LeapFrog Client
 */
@Beta
@Module.ModuleInterface(name = "NameTags", type = Type.Visual, description = "Renders Player information")
public class NameTags extends Module {

    public NameTags() {

    }

    private NumberSetting distance = new NumberSetting("Distance", this, 30, 5, 100, 0);
    private NumberSetting scale = new NumberSetting("Scale", this, 1.0f, 0.1f, 3.0f, 1);

    private BooleanSetting name = new BooleanSetting("Show Name", this, true);
    private BooleanSetting ping = new BooleanSetting("Show Ping", this, true);
    private BooleanSetting health = new BooleanSetting("Show health", this, true);
    private BooleanSetting gameMode = new BooleanSetting("Show GameMode", this, false);
    private BooleanSetting poppedTotems = new BooleanSetting("Popped Totems", this, false);
    private BooleanSetting items = new BooleanSetting("Show Items", this, true);

    private BooleanSetting showArmor = new BooleanSetting("Show Armor", this, true);
    private BooleanSetting showDurability = new BooleanSetting("Show Durability", this, true,
            () -> !showArmor.getValue());
    private BooleanSetting showEnchants = new BooleanSetting("Show Enchantments", this, true,
            () -> !showArmor.getValue());

    private ModeSetting renderSpot = new ModeSetting("Render At", this)
            .add(new SubMode("Top"))
            .add(new SubMode("Side"))
            .setDefault("Top");



    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if(isNullCheck()) return;

        for(Entity entity : mc.world.getEntities()) {
            if(!(entity instanceof PlayerEntity player)) continue;
            if(!player.isAlive() || player == mc.player || mc.player.distanceTo(player) > distance.getValue().floatValue()) {
                continue;
            }

            Vec3d pos = player.getPos();
            Vec3d interpolatedPos = new Vec3d(
                    MathUtil.interpolate(player.prevX, pos.x, event.getTickDelta()),
                    MathUtil.interpolate(player.prevY, pos.y, event.getTickDelta()),
                    MathUtil.interpolate(player.prevZ, pos.z, event.getTickDelta())
            );

            Camera camera = mc.gameRenderer.getCamera();
            Vec3d cameraPos = camera.getPos();
            double playerDistance = cameraPos.distanceTo(interpolatedPos);

            MatrixStack matrices = event.getMatrixStack();
            matrices.push();

            boolean isTopMode = renderSpot.getValue().getName().equalsIgnoreCase("Top");

            double x = interpolatedPos.x - cameraPos.x;
            double y = interpolatedPos.y - cameraPos.y;
            double z = interpolatedPos.z - cameraPos.z;

            if (isTopMode) {
                y += player.getHeight() + 0.5f;
                matrices.translate(x, y, z);

                float yaw = (float) Math.toDegrees(Math.atan2(z, x)) - 90f;
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
            } else {
                y += player.getHeight() / 2.0f;

                float sideOffset = 0.75f;
                double offsetX = Math.cos(Math.toRadians(-camera.getYaw() - 90)) * sideOffset;
                double offsetZ = Math.sin(Math.toRadians(-camera.getYaw() - 90)) * sideOffset;

                matrices.translate(x + offsetX, y, z + offsetZ);

                float yaw = camera.getYaw();
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
            }

            float scaleFactor = Math.max(scale.getValue().floatValue() * 0.025f, 0.025f);
            scaleFactor *= Math.max(1.0f, playerDistance / 20.0f);
            matrices.scale(-scaleFactor, -scaleFactor, scaleFactor);

            String nametagInfo = buildNametagInfo(player);
            float width = FontUtil.regular16.getStringWidth(nametagInfo);
            FontUtil.regular16.drawString(matrices, nametagInfo, -width / 2, 0, getNameColor(player));

            if (showArmor.getValue()) {
                float textHeight = FontUtil.regular16.getFontHeight(nametagInfo);
                float yOffset = isTopMode ? textHeight - 4 : textHeight + 4;
                matrices.translate(0, yOffset, 0);
                renderItems(matrices, player, isTopMode);
            }

            matrices.pop();
        }
    }

    @Subscribe
    public void onRender2D(Render2DEvent event) {
    }

    @Subscribe
    public void onRenderLabel(RenderNametagEvent event) {
        if (event.getEntity() instanceof PlayerEntity && event.getEntity() != mc.player) {
            event.cancel();
        }
    }

    /**
     * Builds the nametag information string based on enabled settings
     */
    private String buildNametagInfo(PlayerEntity player) {
        StringBuilder info = new StringBuilder();

        if (name.getValue()) {
            info.append(player.getName().getString());
        }

        if (gameMode.getValue()) {
            GameMode gm = getEntityGamemode(player);
            if (gm != null) {
                String gmText = "";
                switch (gm) {
                    case CREATIVE: gmText = " [C]"; break;
                    case SURVIVAL: gmText = " [S]"; break;
                    case ADVENTURE: gmText = " [A]"; break;
                    case SPECTATOR: gmText = " [SP]"; break;
                }
                info.append(gmText);
            }
        }

        if (ping.getValue()) {
            info.append(" ").append(getEntityPing(player)).append("ms");
        }

        if (health.getValue()) {
            float playerHealth = player.getHealth() + player.getAbsorptionAmount();
            info.append(" ").append(String.format("%.1f❤", playerHealth));
        }

        if (poppedTotems.getValue()) {
            // int totems = Leapfrog.INSTANCE.getTotemPopManager().getTotemPops(player);
            // if (totems > 0) {
            //     info.append(" -").append(totems);
            // }
        }

        return info.toString();
    }

    /**
     * Determines the color for a player's name based on their status
     */
    private int getNameColor(PlayerEntity player) {
        if (Leapfrog.SOCIAL.isFriend(player.getName().getString())) {
            return 0xFF00AAFF;
        }

        if (player.isInvisible()) {
            return 0xFFFF2500;
        }

        if (player.isSneaking()) {
            return 0xFFFF9900;
        }

        return 0xFFFFFFFF;
    }

    /**
     * Renders items (armor and held items) for a player
     */
    private void renderItems(MatrixStack matrixStack, PlayerEntity player, boolean isTopMode) {
        List<ItemStack> displayItems = new CopyOnWriteArrayList<>();

        if (!player.getOffHandStack().isEmpty()) {
            displayItems.add(player.getOffHandStack());
        }

        for (ItemStack armorStack : player.getInventory().armor) {
            if (!armorStack.isEmpty()) {
                displayItems.add(armorStack);
            }
        }

        if (!player.getMainHandStack().isEmpty()) {
            displayItems.add(player.getMainHandStack());
        }

        Collections.reverse(displayItems);

        int maxEnchantCount = 0;
        for (ItemStack stack : displayItems) {
            if (stack.hasEnchantments() && stack.getEnchantments().getSize() > maxEnchantCount) {
                maxEnchantCount = stack.getEnchantments().getSize();
            }
        }

        float m2 = enchantOffset(maxEnchantCount);

        if (isTopMode) {
            float totalWidth = displayItems.size() * 16;
            float currentX = -totalWidth / 2.0f;

            for (ItemStack stack : displayItems) {
                renderItemAndInfo(matrixStack, stack, currentX, m2);
                currentX += 16;
            }

            if (items.getValue() && !player.getMainHandStack().isEmpty()) {
                String itemName = player.getMainHandStack().getName().getString();
                float nameWidth = FontUtil.regular16.getStringWidth(itemName) / 2.0f;

                matrixStack.scale(0.5f, 0.5f, 0.5f);
                FontUtil.regular12.drawString(matrixStack, itemName, -nameWidth,
                        (m2 + 16 + (showDurability.getValue() ? 3 : 0)) * 2, -1);
                matrixStack.scale(2.0f, 2.0f, 2.0f);
            }
        } else {
            float currentY = 0;

            for (ItemStack stack : displayItems) {
                renderItemAndInfo(matrixStack, stack, 0, currentY);
                currentY += 18;

                if (stack.hasEnchantments() && showEnchants.getValue()) {
                    currentY += Math.min(6, stack.getEnchantments().getSize()) * 4.5f;
                }
            }

            if (items.getValue() && !player.getMainHandStack().isEmpty()) {
                String itemName = player.getMainHandStack().getName().getString();
                matrixStack.scale(0.5f, 0.5f, 0.5f);
                FontUtil.regular12.drawString(matrixStack, itemName, 20, 0, -1);
                matrixStack.scale(2.0f, 2.0f, 2.0f);
            }
        }
    }

    private void renderItemAndInfo(MatrixStack matrixStack, ItemStack stack, float x, float y) {
        matrixStack.push();
        matrixStack.translate(x, y, 0.0f);
        matrixStack.translate(8.0f, 8.0f, 0.0f);
        matrixStack.scale(16.0f, 16.0f, 0.0f);
        matrixStack.multiplyPositionMatrix(new Matrix4f().scaling(1.0f, -1.0f, 0.0f));

        DiffuseLighting.disableGuiDepthLighting();
        renderItem(stack, ModelTransformationMode.GUI, 0xff0000, OverlayTexture.DEFAULT_UV,
                matrixStack, mc.getBufferBuilders().getEntityVertexConsumers(), mc.world, 0);
        mc.getBufferBuilders().getEntityVertexConsumers().draw();
        DiffuseLighting.enableGuiDepthLighting();
        matrixStack.pop();

        renderItemOverlay(matrixStack, stack, (int) x, (int) y);

        matrixStack.scale(0.5f, 0.5f, 0.5f);
        if (showDurability.getValue()) {
            renderDurability(matrixStack, stack, x * 2 + 4.0f, y * 2 - 9.0f);
        }
        if (showEnchants.getValue()) {
            renderEnchants(matrixStack, stack, x * 2 + 4.0f, y * 2);
        }
        matrixStack.scale(2.0f, 2.0f, 2.0f);
    }

    private void renderDurability(MatrixStack matrixStack, ItemStack itemStack, float x, float y) {
        if (!itemStack.isDamageable()) {
            return;
        }
        int maxDamage = itemStack.getMaxDamage();
        int currentDamage = itemStack.getDamage();
        int durability = (int) ((maxDamage - currentDamage) / ((float) maxDamage) * 100.0f);
        float[] hslValues = new float[]{
                durability * 1.2f / 360f,
                1.0f,
                0.5f
        };

        Color durabilityColor = ColorUtil.hslToRGB(hslValues);
        FontUtil.regular12.drawString(matrixStack, durability + "%", x, y, durabilityColor.getRGB());
    }

    /**
     * Renders enchantment information for an item
     */
    private void renderEnchants(MatrixStack matrixStack, ItemStack itemStack, float x, float y) {
        if (itemStack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
            FontUtil.regular12.drawString(matrixStack, "God", x, y, 0xffc34e41);
            return;
        }

        if (!itemStack.hasEnchantments()) {
            return;
        }

        float yOffset = 0;

        for (RegistryEntry<Enchantment> entry : itemStack.getEnchantments().getEnchantments()) {
            int lvl = itemStack.getEnchantments().getLevel(entry);
            Text nameText = Enchantment.getName(entry, lvl);
            String translatedName = nameText.getString();

            StringBuilder enchantString = new StringBuilder();
            if (translatedName.contains("Vanish")) {
                enchantString.append("Van");
            } else if (translatedName.contains("Bind")) {
                enchantString.append("Bind");
            } else {
                int maxLen = lvl > 1 ? 2 : 3;
                if (translatedName.length() > maxLen) {
                    translatedName = translatedName.substring(0, maxLen);
                }
                enchantString.append(translatedName);
                enchantString.append(lvl);
            }

            FontUtil.regular12.drawString(matrixStack, enchantString.toString(), x, y + yOffset, -1);
            yOffset += 9.0f;
        }
    }

    private void renderItemOverlay(MatrixStack matrixStack, ItemStack stack, int x, int y) {
        matrixStack.push();
        if (stack.getCount() != 1) {
            String string = String.valueOf(stack.getCount());
            FontUtil.regular12.drawString(matrixStack, string, x + 17 - mc.textRenderer.getWidth(string), y + 9.0f, -1);
        }
        if (stack.isItemBarVisible()) {
            int i = stack.getItemBarStep();
            int j = stack.getItemBarColor();
            int k = x + 2;
            int l = y + 13;
            RenderUtil.drawRect(matrixStack, k, l, 13, 1, Colors.BLACK);
            RenderUtil.drawRect(matrixStack, k, l, i, 1, j | Colors.BLACK);
        }
        matrixStack.pop();
    }

    /**
     * Renders an item in 3D space
     */
    private void renderItem(ItemStack stack, ModelTransformationMode renderMode, int light, int overlay, MatrixStack matrices,
                            VertexConsumerProvider vertexConsumers, World world, int seed) {
        BakedModel bakedModel = mc.getItemRenderer().getModel(stack, world, null, seed);
        if (stack.isEmpty()) {
            return;
        }
        boolean bl = renderMode == ModelTransformationMode.GUI || renderMode == ModelTransformationMode.GROUND || renderMode == ModelTransformationMode.FIXED;
        if (bl) {
            if (stack.isOf(Items.TRIDENT)) {
                bakedModel = mc.getItemRenderer().getModels().getModelManager().getModel(ModelIdentifier.ofVanilla("trident", "inventory"));
            } else if (stack.isOf(Items.SPYGLASS)) {
                bakedModel = mc.getItemRenderer().getModels().getModelManager().getModel(ModelIdentifier.ofVanilla("spyglass", "inventory"));
            }
        }
        bakedModel.getTransformation().getTransformation(renderMode).apply(false, matrices);
        matrices.translate(-0.5f, -0.5f, -0.5f);
        if (bakedModel.isBuiltin() || stack.isOf(Items.TRIDENT) && !bl) {
            ((IMixinItemRenderer) mc.getItemRenderer()).getBuiltinModelItemRenderer().render(stack, renderMode,
                    matrices, vertexConsumers, light, overlay);
        } else {
            ((IMixinItemRenderer) mc.getItemRenderer()).onRenderBakedItemModel(bakedModel, stack, light,
                    overlay, matrices, this.getItemGlintConsumer(vertexConsumers, RenderLayers.getItemLayer(stack, false), false, stack.hasGlint()));
        }
    }

    /**
     * Creates a consumer for rendering item glint effects
     */
    public VertexConsumer getItemGlintConsumer(VertexConsumerProvider vertexConsumers,
                                               RenderLayer layer, boolean solid, boolean glint) {
        if (glint) {
            return VertexConsumers.union(vertexConsumers.getBuffer(solid ? RenderLayer.getGlint() : RenderLayer.getEntityGlint()), vertexConsumers.getBuffer(layer));
        }
        return vertexConsumers.getBuffer(layer);
    }

    /**
     * Gets the ping of an entity
     */
    public static int getEntityPing(PlayerEntity entity) {
        if (mc.getNetworkHandler() == null) return 0;
        PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(entity.getUuid());
        if (playerListEntry == null) return 0;
        return playerListEntry.getLatency();
    }

    /**
     * Gets the game mode of an entity
     */
    public static GameMode getEntityGamemode(PlayerEntity entity) {
        if (entity == null) return null;
        PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(entity.getUuid());
        return playerListEntry == null ? null : playerListEntry.getGameMode();
    }

    private float enchantOffset(final int n) {
        if (!showEnchants.getValue() || n <= 3) {
            return -18.0f;
        }
        float n2 = -14.0f;
        n2 -= (n - 3) * 4.5f;
        return n2;
    }
}