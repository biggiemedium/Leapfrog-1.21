package dev.px.leapfrog.UI. Hud. Impl;

import dev.px.leapfrog. Leapfrog;
import dev.px.leapfrog.Setting. Impl.BooleanSetting;
import dev.px.leapfrog. Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.UI.Hud.API.DummyRenderer;
import dev. px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog. Util.Math.Vector. Immutable.Vec2d;
import dev.px.leapfrog.Util. Render.RenderUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net. minecraft.client.gui.DrawContext;
import net. minecraft.client.render.GameRenderer;
import net.minecraft.client.texture.PlayerSkinProvider;
import net. minecraft.client.util.SkinTextures;
import net. minecraft.client.util.math.MatrixStack;
import net.minecraft.entity. EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft. item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.ItemStack;
import net.minecraft. item.Items;
import net. minecraft.util.Identifier;
import net.minecraft.world.World;

import java.awt. Color;
import java.util. ArrayList;
import java.util. Comparator;
import java.util.List;

@Element.ElementInterface(name = "Player List", x = 2, y = 70, description = "Displays all nearby players")
public class PlayerListElement extends Element implements DummyRenderer {

    private final NumberSetting scanRadius = new NumberSetting("Scan Radius", this, 75, 10, 350, 5);
    private final NumberSetting rowHeight = new NumberSetting("Row Height", this, 14, 12, 20, 1);
    private final NumberSetting maxPlayers = new NumberSetting("Max Players", this, 10, 3, 25, 0);

    private final BooleanSetting showFriends = new BooleanSetting("Show Friends", this, true);
    private final BooleanSetting showTitle = new BooleanSetting("Show Title", this, true);
    private final BooleanSetting showDistance = new BooleanSetting("Show Distance", this, true);
    private final BooleanSetting showMetadata = new BooleanSetting("Show Metadata", this, true);

    private final ColorSetting titleColor = new ColorSetting("Title Color", this, new Color(200, 200, 200, 255));
    private final ColorSetting textColor = new ColorSetting("Text Color", this, new Color(255, 255, 255, 255));
    private final ColorSetting threatColor = new ColorSetting("Threat Color", this, new Color(255, 50, 50, 255));
    private final ColorSetting waspColor = new ColorSetting("Wasp Color", this, new Color(255, 200, 50, 255));
    private final ColorSetting friendColor = new ColorSetting("Friend Color", this, new Color(40, 155, 255, 255));
    private final ColorSetting newFriendColor = new ColorSetting("New Friend Color", this, new Color(255, 255, 255, 255));
    private final ColorSetting bomberColor = new ColorSetting("Bomber Color", this, new Color(255, 255, 255, 255));

    private final String title = "Players";
    private final float titlePadding = 1f;

    private List<PlayerEntity> nearbyPlayers = new ArrayList<>();
    private long lastUpdateTime = 0;

    public PlayerListElement() {
        super();
        updateSize();
    }

    private void updateNearbyPlayers() {
        if (mc.player == null || mc. world == null) return;

        nearbyPlayers.clear();
        double maxDistSq = scanRadius. getValue().doubleValue() * scanRadius.getValue().doubleValue();

        for (PlayerEntity player :  mc.world.getPlayers()) {
            if (player == mc.player) continue;
            if (player.squaredDistanceTo(mc.player) > maxDistSq) continue;

            // Filter friends if showFriends is disabled
            if (!showFriends. getValue() && Leapfrog.SOCIAL.isFriend(player.getName().getString())) {
                continue;
            }

            nearbyPlayers.add(player);
        }

        // Sort by distance
        nearbyPlayers.sort(Comparator.comparingDouble(p -> p.squaredDistanceTo(mc.player)));

        // Cap the list to prevent overflow
        int maxPlayerCount = maxPlayers.getValue().intValue();
        if (nearbyPlayers.size() > maxPlayerCount) {
            nearbyPlayers = nearbyPlayers. subList(0, maxPlayerCount);
        }
    }

    private void updateSize() {
        int visibleCount = Math. max(nearbyPlayers.size(), 1);

        float rowHeightValue = rowHeight. getValue().floatValue();
        float titleHeight = showTitle.getValue() ? getTextHeight(title) + titlePadding * 2 + 1 : 0;
        float contentHeight = visibleCount * rowHeightValue;
        float height = titleHeight + contentHeight + 4;
        float width = 80;

        if (showTitle. getValue()) {
            width = Math.max(width, getTextWidth(title) + 12);
        }

        // Slightly increase width if showing metadata
        if (showMetadata.getValue()) {
            width = Math.max(width, 110);
        }

        setSize(new Vec2d(width, height));
    }

    private Identifier getPlayerSkinTexture(PlayerEntity player) {
        PlayerSkinProvider provider = MinecraftClient.getInstance().getSkinProvider();
        SkinTextures textures = provider. getSkinTextures(player.getGameProfile());
        return textures. texture();
    }

    private void drawPlayerFace(MatrixStack matrices, Identifier skinTexture, float x, float y, float size) {
        RenderSystem.setShader(GameRenderer::getPositionTexProgram);
        RenderSystem. setShaderTexture(0, skinTexture);
        RenderSystem.enableBlend();
        RenderSystem. defaultBlendFunc();

        DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());

        // Draw the face (front layer) - UV coordinates:  8, 8 to 16, 16 in a 64x64 texture
        context. drawTexture(skinTexture, (int)x, (int)y, (int)size, (int)size, 8, 8, 8, 8, 64, 64);

        // Draw the face overlay (hat layer) - UV coordinates: 40, 8 to 48, 16 in a 64x64 texture
        context.drawTexture(skinTexture, (int)x, (int)y, (int)size, (int)size, 40, 8, 8, 8, 64, 64);

        RenderSystem.disableBlend();
    }

    private boolean hasNetheriteArmor(PlayerEntity player) {
        for (ItemStack armorStack : player.getArmorItems()) {
            if (armorStack.getItem() instanceof ArmorItem armorItem) {
                if (armorItem.getMaterial().value() == ArmorMaterials.NETHERITE.value()) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hasDiamondArmor(PlayerEntity player) {
        for (ItemStack armorStack : player.getArmorItems()) {
            if (armorStack.getItem() instanceof ArmorItem armorItem) {
                if (armorItem.getMaterial().value() == ArmorMaterials. DIAMOND.value()) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hasNoArmor(PlayerEntity player) {
        for (ItemStack armorStack : player.getArmorItems()) {
            if (! armorStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private boolean isWearingElytra(PlayerEntity player) {
        ItemStack chestplate = player.getEquippedStack(EquipmentSlot.CHEST);
        return chestplate.getItem() == Items.ELYTRA;
    }

    private boolean isHoldingBed(PlayerEntity player) {
        ItemStack mainHand = player.getMainHandStack();
        ItemStack offHand = player.getOffHandStack();

        return mainHand.getItem().toString().contains("bed") ||
                offHand.getItem().toString().contains("bed");
    }

    private boolean isHoldingEndCrystal(PlayerEntity player) {
        ItemStack mainHand = player.getMainHandStack();
        ItemStack offHand = player.getOffHandStack();

        return mainHand. getItem() == Items.END_CRYSTAL ||
                offHand.getItem() == Items.END_CRYSTAL;
    }

    private boolean isInNether(PlayerEntity player) {
        return player.getWorld().getRegistryKey() == World.NETHER;
    }

    private boolean isFriend(PlayerEntity player) {
        return Leapfrog. SOCIAL.isFriend(player. getName().getString());
    }

    private String getPlayerLabel(PlayerEntity player) {
        // Check for FRIEND first (highest priority if they're a friend)
        if (isFriend(player)) {
            return "FRIEND";
        }

        // Check for BOMBER (in nether with bed)
        if (isInNether(player) && isHoldingBed(player)) {
            return "BOMBER";
        }

        // Check for WASP (wearing elytra and flying)
        if (isWearingElytra(player) && player.isFallFlying()) {
            return "WASP";
        }

        // Check for THREAT (wearing netherite/diamond armor OR holding end crystals)
        if (hasNetheriteArmor(player) || hasDiamondArmor(player) || isHoldingEndCrystal(player)) {
            return "THREAT";
        }

        // Check for NEW FRIEND (no armor)
        if (hasNoArmor(player)) {
            return "NEW FRIEND";
        }

        return null;
    }

    private Color getLabelColor(String label) {
        if (label == null) return textColor.getValue();

        return switch (label) {
            case "FRIEND" -> friendColor. getValue();
            case "THREAT" -> threatColor.getValue();
            case "WASP" -> waspColor.getValue();
            case "NEW FRIEND" -> newFriendColor.getValue();
            case "BOMBER" -> bomberColor.getValue();
            default -> textColor.getValue();
        };
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime > 200) {
            updateNearbyPlayers();
            updateSize();
            lastUpdateTime = currentTime;
        }

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        renderBackground(matrices, x, y, width, height);

        float currentY = y + 2;

        // Render title
        if (showTitle.getValue()) {
            float titleWidth = getTextWidth(title);
            float titleX = x + (width - titleWidth) / 2;
            float titleY = currentY + titlePadding;

            renderText(matrices, title, titleX, titleY, titleColor.getValue().getRGB());

            float lineY = titleY + getTextHeight(title) + 0.5f;
            RenderUtil.drawLine(matrices, x + width * 0.2f, lineY, x + width * 0.8f, lineY, 1f,
                    new Color(titleColor.getValue().getRed(), titleColor.getValue().getGreen(),
                            titleColor.getValue().getBlue(), titleColor.getValue().getAlpha() * 3/4).getRGB());

            currentY = lineY + 2;
        }

        // Check for nearby players
        if (nearbyPlayers.isEmpty()) {
            String noPlayers = "No nearby players";
            float noPlayersWidth = getTextWidth(noPlayers);
            float noPlayersX = x + (width - noPlayersWidth) / 2;
            renderText(matrices, noPlayers, noPlayersX, currentY + 3,
                    new Color(textColor.getValue().getRed(), textColor.getValue().getGreen(),
                            textColor.getValue().getBlue(), textColor.getValue().getAlpha() / 2).getRGB());
            return;
        }

        // Render players
        float rowHeightValue = rowHeight.getValue().floatValue();
        float faceSize = 12;

        for (PlayerEntity player : nearbyPlayers) {
            // Render player face using skin texture
            Identifier skinTexture = getPlayerSkinTexture(player);
            drawPlayerFace(matrices, skinTexture, x + 3, currentY, faceSize);

            // Build player info string
            String playerName = player.getName().getString();
            String label = showMetadata.getValue() ? getPlayerLabel(player) : null;

            float textY = currentY + (rowHeightValue - getTextHeight(playerName)) / 2;
            float currentX = x + 18;

            renderText(matrices, playerName, currentX, textY, textColor.getValue().getRGB());
            currentX += getTextWidth(playerName);

            if (showDistance.getValue()) {
                int distance = (int) Math.sqrt(player.squaredDistanceTo(mc.player));
                String distanceText = " (" + distance + "m)";
                renderText(matrices, distanceText, currentX, textY, textColor.getValue().getRGB());
                currentX += getTextWidth(distanceText);
            }

            if (showMetadata.getValue() && label != null) {
                String labelText = " [" + label + "]";
                Color labelColor = getLabelColor(label);
                renderText(matrices, labelText, currentX, textY, labelColor.getRGB());
            }

            currentY += rowHeightValue;
        }
    }

    @Override
    public void renderDummy(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        float x = (float) getPosition().x;
        float y = (float) getPosition().y;

        // Calculate proper dummy height
        int dummyPlayerCount = 2;
        float rowHeightValue = rowHeight.getValue().floatValue();
        float titleHeight = showTitle.getValue() ? getTextHeight(title) + titlePadding * 2 + 1 : 0;
        float contentHeight = dummyPlayerCount * rowHeightValue;
        float height = titleHeight + contentHeight + 4;
        float width = showMetadata.getValue() ? 110 : 80;

        if (showTitle.getValue()) {
            width = Math.max(width, getTextWidth(title) + 12);
        }

        renderBackground(matrices, x, y, width, height);

        float currentY = y + 2;

        if (showTitle.getValue()) {
            float titleWidth = getTextWidth(title);
            float titleX = x + (width - titleWidth) / 2;
            float titleY = currentY + titlePadding;

            renderText(matrices, title, titleX, titleY, titleColor.getValue().getRGB());

            float lineY = titleY + getTextHeight(title) + 0.5f;
            RenderUtil.drawLine(matrices, x + width * 0.2f, lineY, x + width * 0.8f, lineY, 1f,
                    titleColor.getValue().getRGB());

            currentY = lineY + 2;
        }

        // Render dummy player entries
        if (showMetadata.getValue()) {
            String[] dummyTexts = {
                    "Player1 (15m) [FRIEND]",
                    "Player2 (32m) [THREAT]"
            };

            Color[] dummyColors = {
                    friendColor.getValue(),
                    threatColor.getValue()
            };

            for (int i = 0; i < dummyTexts.length; i++) {
                renderText(matrices, dummyTexts[i], x + 18,
                        currentY + (rowHeightValue - getTextHeight(dummyTexts[i])) / 2,
                        dummyColors[i].getRGB());
                currentY += rowHeightValue;
            }
        } else {
            // Without metadata, just show simple names with distance if enabled
            String[] dummyTexts = {
                    showDistance.getValue() ? "Player1 (15m)" : "Player1",
                    showDistance.getValue() ? "Player2 (32m)" : "Player2"
            };

            for (String text : dummyTexts) {
                renderText(matrices, text, x + 18,
                        currentY + (rowHeightValue - getTextHeight(text)) / 2,
                        textColor.getValue().getRGB());
                currentY += rowHeightValue;
            }
        }
    }
}