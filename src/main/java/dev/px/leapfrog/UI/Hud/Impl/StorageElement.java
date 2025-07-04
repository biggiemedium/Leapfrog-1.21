package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.awt.Color;
import java.util.*;

@Element.ElementInterface(name = "Storage", description = "Display storage container items", x = 5, y = 80)
public class StorageElement extends Element {

    // Settings
    private final BooleanSetting iconOnlyMode = new BooleanSetting("Icon Only Mode", this, false);
    private final NumberSetting rowHeight = new NumberSetting("Row Height", this, 16, 15, 24, 1);
    private final BooleanSetting showCount = new BooleanSetting("Show Count", this, true,
            () -> iconOnlyMode.getValue());
    private final BooleanSetting showTitle = new BooleanSetting("Show Title", this, true);
    private final ColorSetting titleColor = new ColorSetting("Title Color", this, new Color(200, 200, 200, 255));
    private final ColorSetting textColor = new ColorSetting("Text Color", this, new Color(255, 255, 255, 255));

    private final String title = "Storage";
    private final float titlePadding = 2f;

    private static class TrackedItem {
        final Item item;
        final String name;
        int count;
        boolean visible;
        final Animation slideAnimation;
        ItemStack itemStack;

        public TrackedItem(Item item, String name) {
            this.item = item;
            this.name = name;
            this.count = 0;
            this.visible = false;
            this.slideAnimation = new Animation(300f, false, Easing.CUBIC_OUT);
            this.itemStack = new ItemStack(item);
        }

        public float getAnimationFactor() {
            return (float) slideAnimation.getAnimationFactor();
        }

        public boolean updateVisibility(boolean hadItems) {
            boolean hasItems = count > 0;

            if (hasItems != hadItems) {
                slideAnimation.setState(hasItems);
                visible = hasItems;
                return true;
            }

            return false;
        }
    }

    private final List<TrackedItem> trackedItems = Arrays.asList(
            new TrackedItem(Items.CHEST, "Chests"),
            new TrackedItem(Items.BARREL, "Barrels"),
            new TrackedItem(Items.SHULKER_BOX, "Shulker Boxes"),
            new TrackedItem(Items.WHITE_SHULKER_BOX, "White Shulkers"),
            new TrackedItem(Items.ORANGE_SHULKER_BOX, "Orange Shulkers"),
            new TrackedItem(Items.MAGENTA_SHULKER_BOX, "Magenta Shulkers"),
            new TrackedItem(Items.LIGHT_BLUE_SHULKER_BOX, "Light Blue Shulkers"),
            new TrackedItem(Items.YELLOW_SHULKER_BOX, "Yellow Shulkers"),
            new TrackedItem(Items.LIME_SHULKER_BOX, "Lime Shulkers"),
            new TrackedItem(Items.PINK_SHULKER_BOX, "Pink Shulkers"),
            new TrackedItem(Items.GRAY_SHULKER_BOX, "Gray Shulkers"),
            new TrackedItem(Items.LIGHT_GRAY_SHULKER_BOX, "Light Gray Shulkers"),
            new TrackedItem(Items.CYAN_SHULKER_BOX, "Cyan Shulkers"),
            new TrackedItem(Items.PURPLE_SHULKER_BOX, "Purple Shulkers"),
            new TrackedItem(Items.BLUE_SHULKER_BOX, "Blue Shulkers"),
            new TrackedItem(Items.BROWN_SHULKER_BOX, "Brown Shulkers"),
            new TrackedItem(Items.GREEN_SHULKER_BOX, "Green Shulkers"),
            new TrackedItem(Items.RED_SHULKER_BOX, "Red Shulkers"),
            new TrackedItem(Items.BLACK_SHULKER_BOX, "Black Shulkers"),
            new TrackedItem(Items.ENDER_CHEST, "Ender Chests")
    );

    private long lastUpdateTime = 0;

    public StorageElement() {
        super();
        updateSize();
    }

    private void updateItemCounts() {
        if (mc.player == null) return;

        for (TrackedItem trackedItem : trackedItems) {
            boolean hadItems = trackedItem.count > 0;
            trackedItem.count = 0;

            for (int i = 0; i < mc.player.getInventory().size(); i++) {
                if (mc.player.getInventory().getStack(i).getItem() == trackedItem.item) {
                    trackedItem.count += mc.player.getInventory().getStack(i).getCount();
                }
            }

            trackedItem.updateVisibility(hadItems);
        }
    }

    private void updateSize() {
        int visibleCount = 0;
        for (TrackedItem item : trackedItems) {
            if (item.count > 0 || item.getAnimationFactor() > 0) {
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

        // Calculate width based on mode
        if (iconOnlyMode.getValue()) {
            // In icon only mode, calculate width based on item icons only
            width = Math.max(width, rowHeightValue + 8); // Icon + padding
        } else {
            // In normal mode, calculate width based on text + icons
            for (TrackedItem item : trackedItems) {
                String text = item.name;
                if (showCount.getValue()) {
                    text += ": " + item.count;
                }
                width = Math.max(width, rowHeightValue + 4 + getTextWidth(text) + 8);
            }
        }

        width = Math.max(width, 90);

        setSize(new Vec2d(width, height));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime > 200) {
            updateItemCounts();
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

        // Render title using new text rendering methods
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

        boolean hasVisibleItems = false;
        for (TrackedItem item : trackedItems) {
            if (item.count > 0 || item.getAnimationFactor() > 0) {
                hasVisibleItems = true;
                break;
            }
        }

        // Render "no items" message using new text rendering methods
        if (!hasVisibleItems && !showTitle.getValue()) {
            String noItems = "No storage";
            float noItemsWidth = getTextWidth(noItems);
            float noItemsX = x + (width - noItemsWidth) / 2;
            float noItemsY = y + (height - getTextHeight(noItems)) / 2;

            renderText(matrices, noItems, noItemsX, noItemsY,
                    new Color(textColor.getValue().getRed(), textColor.getValue().getGreen(),
                            textColor.getValue().getBlue(), textColor.getValue().getAlpha() / 2).getRGB());
        }

        // Render tracked items
        for (TrackedItem item : trackedItems) {
            float animFactor = item.getAnimationFactor();

            if (animFactor <= 0 && item.count <= 0) continue;

            float alpha = animFactor;
            float offsetX = (1.0f - animFactor) * width;

            Color renderedColor = new Color(
                    textColor.getValue().getRed(),
                    textColor.getValue().getGreen(),
                    textColor.getValue().getBlue(),
                    (int)(textColor.getValue().getAlpha() * alpha)
            );

            matrices.push();
            matrices.translate(offsetX, 0, 0);

            float itemX = x + 4;
            float itemY = currentY;

            // Render item icon
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1f, 1f, 1f, alpha);

            DrawContext itemContext = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
            itemContext.drawItem(item.itemStack, (int)itemX, (int)itemY);

            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.disableBlend();

            // Render item text only if not in icon only mode
            if (!iconOnlyMode.getValue()) {
                String text = item.name;
                if (showCount.getValue()) {
                    text += ": " + item.count;
                }

                renderText(matrices, text, x + rowHeightValue + 6,
                        currentY + (rowHeightValue - getTextHeight(text)) / 2,
                        renderedColor.getRGB());
            }

            matrices.pop();

            currentY += rowHeightValue;
        }
    }
}