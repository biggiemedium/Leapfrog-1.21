package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Leapfrog;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.awt.Color;
import java.util.*;

@Element.ElementInterface(name = "Entities", description = "Display nearby entities", x = 100, y = 150)
public class EntityElement extends Element {

    private final ModeSetting displayMode = new ModeSetting("Display Mode", this)
            .add(new SubMode("Compact"))
            .add(new SubMode("Detailed"))
            .setDefault("Compact");

    private final NumberSetting rowHeight = new NumberSetting("Row Height", this, 16, 15, 24, 1);
    private final NumberSetting scanRadius = new NumberSetting("Scan Radius", this, 75, 10, 150, 5);
    private final BooleanSetting showCount = new BooleanSetting("Show Count", this, true);
    private final BooleanSetting showTitle = new BooleanSetting("Show Title", this, true);

    private final ColorSetting titleColor = new ColorSetting("Title Color", this, new Color(200, 200, 200, 255));
    private final ColorSetting textColor = new ColorSetting("Text Color", this, new Color(255, 255, 255, 255));

    // Entity type settings
    private final BooleanSetting showPlayers = new BooleanSetting("Players", this, true);
    private final BooleanSetting showMonsters = new BooleanSetting("Monsters", this, true);
    private final BooleanSetting showAnimals = new BooleanSetting("Animals", this, false);
    private final BooleanSetting showNeutrals = new BooleanSetting("Neutrals", this, false);
    private final BooleanSetting showInvisibles = new BooleanSetting("Invisibles", this, true);
    private final BooleanSetting showFriends = new BooleanSetting("Friends", this, true);

    private final String title = "Entities";
    private final float titlePadding = 2f;

    private static class TrackedEntity {
        final Item item;
        final String name;
        final String shortName;
        final BooleanSetting enabledSetting;
        int count;
        boolean visible;
        final Animation slideAnimation;
        ItemStack itemStack;

        public TrackedEntity(Item item, String name, String shortName, BooleanSetting enabledSetting) {
            this.item = item;
            this.name = name;
            this.shortName = shortName;
            this.enabledSetting = enabledSetting;
            this.count = 0;
            this.visible = false;
            this.slideAnimation = new Animation(300f, false, Easing.CUBIC_OUT);
            this.itemStack = new ItemStack(item);
        }

        public float getAnimationFactor() {
            return (float) slideAnimation.getAnimationFactor();
        }

        public boolean updateVisibility(boolean hadEntities) {
            boolean hasEntities = count > 0 && enabledSetting.getValue();

            if (hasEntities != hadEntities) {
                slideAnimation.setState(hasEntities);
                visible = hasEntities;
                return true;
            }

            return false;
        }
    }

    private final List<TrackedEntity> trackedEntities = Arrays.asList(
            new TrackedEntity(Items.PLAYER_HEAD, "Players", "Players", showPlayers),
            new TrackedEntity(Items.ZOMBIE_HEAD, "Monsters", "Monsters", showMonsters),
            new TrackedEntity(Items.COW_SPAWN_EGG, "Animals", "Animals", showAnimals),
            new TrackedEntity(Items.VILLAGER_SPAWN_EGG, "Neutrals", "Neutrals", showNeutrals)
    );

    private long lastUpdateTime = 0;

    public EntityElement() {
        super();
        updateSize();
    }

    private void updateEntityCounts() {
        if (mc.player == null || mc.world == null) return;

        // Store previous counts and reset
        for (TrackedEntity entity : trackedEntities) {
            boolean hadEntities = entity.count > 0;
            entity.count = 0;
            entity.updateVisibility(hadEntities);
        }

        double maxDistSq = scanRadius.getValue().doubleValue() * scanRadius.getValue().doubleValue();

        // Count entities by type
        for (Entity entity : mc.world.getEntities()) {
            if (entity == null || entity == mc.player) continue;
            if (!(entity instanceof LivingEntity)) continue;
            if (entity.squaredDistanceTo(mc.player) > maxDistSq) continue;
            if (entity.isInvisible() && !showInvisibles.getValue()) continue;

            if (entity instanceof PlayerEntity) {
                if (showPlayers.getValue()) {
                    boolean isFriend = Leapfrog.SOCIAL.isFriend(entity.getName().getString());
                    if ((isFriend && showFriends.getValue()) || !isFriend) {
                        trackedEntities.get(0).count++;
                    }
                }
            } else {
                switch (entity.getType().getSpawnGroup()) {
                    case MONSTER -> {
                        if (showMonsters.getValue()) trackedEntities.get(1).count++;
                    }
                    case CREATURE -> {
                        if (showAnimals.getValue()) trackedEntities.get(2).count++;
                    }
                    default -> {
                        if (showNeutrals.getValue()) trackedEntities.get(3).count++;
                    }
                }
            }
        }

        // Update animations with new counts
        for (TrackedEntity entity : trackedEntities) {
            boolean hasEntities = entity.count > 0;
            entity.updateVisibility(!hasEntities); // Pass opposite of current state
        }
    }

    private void updateSize() {
        int visibleCount = 0;
        for (TrackedEntity entity : trackedEntities) {
            if ((entity.count > 0 || entity.getAnimationFactor() > 0) && entity.enabledSetting.getValue()) {
                visibleCount++;
            }
        }

        visibleCount = Math.max(visibleCount, 1);

        float rowHeightValue = rowHeight.getValue().floatValue();
        float titleHeight = showTitle.getValue() ? getTextHeight(title) + titlePadding * 2 + 2 : 0;
        float contentHeight = visibleCount * rowHeightValue;
        float height = titleHeight + contentHeight + 6;
        float width = 0;

        if (showTitle.getValue()) {
            width = Math.max(width, getTextWidth(title) + 16);
        }

        String mode = displayMode.getValue().getName();
        for (TrackedEntity entity : trackedEntities) {
            String text = "Compact".equals(mode) ? entity.shortName : entity.name;
            if (showCount.getValue()) {
                text += ": " + entity.count;
            }
            width = Math.max(width, rowHeightValue + 4 + getTextWidth(text) + 8);
        }

        width = Math.max(width, "Compact".equals(mode) ? 100 : 140);
        setSize(new Vec2d(width, height));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime > 200) {
            updateEntityCounts();
            updateSize();
            lastUpdateTime = currentTime;
        }

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        renderBackground(matrices, x, y, width, height);

        float currentY = y + 3;

        // Render title
        if (showTitle.getValue()) {
            float titleWidth = getTextWidth(title);
            float titleX = x + (width - titleWidth) / 2;
            float titleY = currentY + titlePadding;

            renderText(matrices, title, titleX, titleY, titleColor.getValue().getRGB());

            float lineY = titleY + getTextHeight(title) + 1;
            RenderUtil.drawLine(matrices, x + width * 0.2f, lineY, x + width * 0.8f, lineY, 1f,
                    new Color(titleColor.getValue().getRed(), titleColor.getValue().getGreen(),
                            titleColor.getValue().getBlue(), titleColor.getValue().getAlpha() * 3/4).getRGB());

            currentY = lineY + 3;
        }

        // Check for visible entities
        boolean hasVisibleEntities = trackedEntities.stream()
                .anyMatch(entity -> (entity.count > 0 || entity.getAnimationFactor() > 0) && entity.enabledSetting.getValue());

        if (!hasVisibleEntities) {
            String noEntities = "No nearby entities";
            float noEntitiesWidth = getTextWidth(noEntities);
            float noEntitiesX = x + (width - noEntitiesWidth) / 2;
            renderText(matrices, noEntities, noEntitiesX, currentY,
                    new Color(textColor.getValue().getRed(), textColor.getValue().getGreen(),
                            textColor.getValue().getBlue(), textColor.getValue().getAlpha() / 2).getRGB());
            return;
        }

        // Render entities
        float rowHeightValue = rowHeight.getValue().floatValue();
        String mode = displayMode.getValue().getName();

        for (TrackedEntity entity : trackedEntities) {
            float animFactor = entity.getAnimationFactor();
            if (animFactor <= 0 && entity.count <= 0) continue;
            if (!entity.enabledSetting.getValue()) continue;

            String text = "Compact".equals(mode) ? entity.shortName : entity.name;
            if (showCount.getValue()) {
                text += ": " + entity.count;
            }

            Color renderedColor = new Color(
                    textColor.getValue().getRed(),
                    textColor.getValue().getGreen(),
                    textColor.getValue().getBlue(),
                    Math.max(1, (int)(textColor.getValue().getAlpha() * animFactor))
            );

            matrices.push();
            matrices.translate((1.0f - animFactor) * width, 0, 0);

            // Render item icon
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);

            DrawContext itemContext = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
            itemContext.drawItem(entity.itemStack, (int)(x + 4), (int)currentY);

            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.disableBlend();

            // Render text
            renderText(matrices, text, x + rowHeightValue + 6,
                    currentY + (rowHeightValue - getTextHeight(text)) / 2,
                    renderedColor.getRGB());

            matrices.pop();
            currentY += rowHeightValue;
        }
    }
}