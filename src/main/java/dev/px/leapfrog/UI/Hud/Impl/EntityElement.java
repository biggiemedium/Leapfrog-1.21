package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.UI.Hud.API.DummyRenderer;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;
import java.util.*;

@Element.ElementInterface(name = "Entities", description = "Display nearby entity counts", x = 5, y = 100)
public class EntityElement extends Element implements DummyRenderer {

    private final NumberSetting range = new NumberSetting("Range", this, 32, 16, 64, 1);
    private final NumberSetting rowHeight = new NumberSetting("Row Height", this, 16, 15, 24, 1);
    private final BooleanSetting showCount = new BooleanSetting("Show Count", this, true);
    private final BooleanSetting showTitle = new BooleanSetting("Show Title", this, true);
    private final BooleanSetting showPlayers = new BooleanSetting("Show Players", this, true);
    private final BooleanSetting showHostiles = new BooleanSetting("Show Hostiles", this, true);
    private final BooleanSetting showPassives = new BooleanSetting("Show Passives", this, false);
    private final ColorSetting titleColor = new ColorSetting("Title Color", this, new Color(200, 200, 200, 255));
    private final ColorSetting textColor = new ColorSetting("Text Color", this, new Color(255, 255, 255, 255));

    private final String title = "Entities";
    private final float titlePadding = 2f;

    private static class TrackedEntityType {
        final String name;
        final Class<? extends Entity> entityClass;
        int count;
        boolean visible;
        final Animation slideAnimation;

        public TrackedEntityType(String name, Class<? extends Entity> entityClass) {
            this.name = name;
            this.entityClass = entityClass;
            this.count = 0;
            this.visible = false;
            this.slideAnimation = new Animation(300f, false, Easing.CUBIC_OUT);
        }

        public float getAnimationFactor() {
            return (float) slideAnimation.getAnimationFactor();
        }

        public boolean updateVisibility(boolean hadEntities) {
            boolean hasEntities = count > 0;

            if (hasEntities != hadEntities) {
                slideAnimation.setState(hasEntities);
                visible = hasEntities;
                return true;
            }

            return false;
        }
    }

    private final List<TrackedEntityType> trackedEntityTypes = Arrays.asList(
            new TrackedEntityType("Players", PlayerEntity.class),
            new TrackedEntityType("Hostiles", HostileEntity.class),
            new TrackedEntityType("Passives", PassiveEntity.class)
    );

    private long lastUpdateTime = 0;

    public EntityElement() {
        super();
        updateSize();
    }

    private void updateEntityCounts() {
        if (mc.player == null || mc.world == null) return;

        double rangeValue = range.getValue().doubleValue();

        // Store previous counts for visibility tracking
        boolean[] hadEntities = new boolean[trackedEntityTypes.size()];
        for (int i = 0; i < trackedEntityTypes.size(); i++) {
            hadEntities[i] = trackedEntityTypes.get(i).count > 0;
            trackedEntityTypes.get(i).count = 0;
        }

        // Count entities of each type within range using the same pattern as TargetManager
        mc.world.getEntities().forEach(entity -> {
            if (entity == null || entity == mc.player) return;
            
            double distance = entity.distanceTo(mc.player);
            if (distance > rangeValue) return;

            if (entity instanceof PlayerEntity && showPlayers.getValue()) {
                trackedEntityTypes.get(0).count++; // Players
            } else if (entity instanceof HostileEntity && showHostiles.getValue()) {
                trackedEntityTypes.get(1).count++; // Hostiles
            } else if (entity instanceof PassiveEntity && showPassives.getValue()) {
                trackedEntityTypes.get(2).count++; // Passives
            }
        });

        // Update visibility after counting
        for (int i = 0; i < trackedEntityTypes.size(); i++) {
            trackedEntityTypes.get(i).updateVisibility(hadEntities[i]);
        }
    }

    private boolean shouldShowEntityType(TrackedEntityType entityType) {
        if (entityType.entityClass == PlayerEntity.class) {
            return showPlayers.getValue();
        } else if (entityType.entityClass == HostileEntity.class) {
            return showHostiles.getValue();
        } else if (entityType.entityClass == PassiveEntity.class) {
            return showPassives.getValue();
        }
        return true;
    }

    private void updateSize() {
        int visibleCount = 0;
        for (TrackedEntityType entityType : trackedEntityTypes) {
            if (shouldShowEntityType(entityType) && (entityType.count > 0 || entityType.getAnimationFactor() > 0)) {
                visibleCount++;
            }
        }

        // Only set minimum size if we have any entity types enabled
        boolean hasEnabledTypes = showPlayers.getValue() || showHostiles.getValue() || showPassives.getValue();
        if (hasEnabledTypes) {
            visibleCount = Math.max(visibleCount, 1);
        }

        float rowHeightValue = rowHeight.getValue().floatValue();
        float titleHeight = showTitle.getValue() ? getTextHeight(title) + titlePadding * 2 + 2 : 0;

        float contentHeight = visibleCount * rowHeightValue;
        float height = titleHeight + contentHeight + 6;
        float width = 0;

        if (showTitle.getValue()) {
            width = Math.max(width, getTextWidth(title) + 16);
        }

        for (TrackedEntityType entityType : trackedEntityTypes) {
            if (shouldShowEntityType(entityType)) {
                String text = entityType.name;
                if (showCount.getValue()) {
                    text += ": " + entityType.count;
                }
                width = Math.max(width, getTextWidth(text) + 16);
            }
        }

        width = Math.max(width, 90);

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

        // Use the global background system
        renderBackground(matrices, x, y, width, height);

        float rowHeightValue = rowHeight.getValue().floatValue();
        float currentY = y + 3;

        // Render title
        if (showTitle.getValue()) {
            float titleWidth = getTextWidth(title);
            float titleX = x + (width - titleWidth) / 2;
            float titleY = currentY + titlePadding;

            renderText(matrices, title, titleX, titleY, titleColor.getValue().getRGB());

            float lineY = titleY + getTextHeight(title) + 1;
            RenderUtil.drawLine(
                    matrices,
                    x + width * 0.2f, lineY,
                    x + width * 0.8f, lineY,
                    1f,
                    new Color(titleColor.getValue().getRed(),
                            titleColor.getValue().getGreen(),
                            titleColor.getValue().getBlue(),
                            titleColor.getValue().getAlpha() * 3/4).getRGB()
            );

            currentY = lineY + 3;
        }

        boolean hasVisibleEntities = false;
        for (TrackedEntityType entityType : trackedEntityTypes) {
            if (shouldShowEntityType(entityType) && (entityType.count > 0 || entityType.getAnimationFactor() > 0)) {
                hasVisibleEntities = true;
                break;
            }
        }

        // Render "no entities" message when appropriate
        if (!hasVisibleEntities && !showTitle.getValue()) {
            String noEntities;
            if (!showPlayers.getValue() && !showHostiles.getValue() && !showPassives.getValue()) {
                noEntities = "All types disabled";
            } else {
                noEntities = "No entities";
            }
            float noEntitiesWidth = getTextWidth(noEntities);
            float noEntitiesX = x + (width - noEntitiesWidth) / 2;
            float noEntitiesY = y + (height - getTextHeight(noEntities)) / 2;

            renderText(matrices, noEntities, noEntitiesX, noEntitiesY,
                    new Color(textColor.getValue().getRed(), textColor.getValue().getGreen(),
                            textColor.getValue().getBlue(), textColor.getValue().getAlpha() / 2).getRGB());
        }

        // Render tracked entity types
        for (TrackedEntityType entityType : trackedEntityTypes) {
            if (!shouldShowEntityType(entityType)) continue;
            
            float animFactor = entityType.getAnimationFactor();

            if (animFactor <= 0 && entityType.count <= 0) continue;

            float alpha = animFactor;
            float offsetX = (1.0f - animFactor) * width;

            String text = entityType.name;
            if (showCount.getValue()) {
                text += ": " + entityType.count;
            }

            Color renderedColor = new Color(
                    textColor.getValue().getRed(),
                    textColor.getValue().getGreen(),
                    textColor.getValue().getBlue(),
                    (int)(textColor.getValue().getAlpha() * alpha)
            );

            matrices.push();
            matrices.translate(offsetX, 0, 0);

            // Render entity text
            renderText(matrices, text, x + 8,
                    currentY + (rowHeightValue - getTextHeight(text)) / 2,
                    renderedColor.getRGB());

            matrices.pop();

            currentY += rowHeightValue;
        }
    }

    @Override
    public void renderDummy(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        // Set dummy data for preview
        if (showPlayers.getValue()) {
            trackedEntityTypes.get(0).count = 3; // Players
        }
        if (showHostiles.getValue()) {
            trackedEntityTypes.get(1).count = 5; // Hostiles
        }
        if (showPassives.getValue()) {
            trackedEntityTypes.get(2).count = 2; // Passives
        }

        // Force animations to full visibility for dummy rendering
        for (TrackedEntityType entityType : trackedEntityTypes) {
            if (entityType.count > 0) {
                entityType.slideAnimation.setState(true);
            }
        }

        updateSize();
        render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldRenderDummy() {
        return true;
    }
}