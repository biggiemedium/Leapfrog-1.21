package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.UI.Hud.API.Anchor;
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

@Element.ElementInterface(name = "CrystalPVP", description = "Display crystal PVP related items", x = 5, y = 50, anchor = Anchor.TOP_RIGHT)
public class CrystalPVPElement extends Element {

    private final BooleanSetting showBackground = new BooleanSetting("Show Background", this, true);
    private final NumberSetting rowHeight = new NumberSetting("Row Height", this, 16, 15, 24, 1);
    private final NumberSetting cornerRadius = new NumberSetting("Corner Radius", this, 4, 0, 10, 0.5f);
    private final BooleanSetting showCount = new BooleanSetting("Show Count", this, true);
    private final BooleanSetting showTitle = new BooleanSetting("Show Title", this, true);
    private final ColorSetting titleColor = new ColorSetting("Title Color", this, new Color(200, 200, 200, 255));

    private final ColorSetting backgroundColor = new ColorSetting("Background Color", this, new Color(20, 20, 20, 180));
    private final ColorSetting textColor = new ColorSetting("Text Color", this, new Color(255, 255, 255, 255));

    private final String title = "Resources";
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
            new TrackedItem(Items.TOTEM_OF_UNDYING, "Totems"),
            new TrackedItem(Items.END_CRYSTAL, "Crystals"),
            new TrackedItem(Items.OBSIDIAN, "Obsidian"),
            new TrackedItem(Items.ENCHANTED_GOLDEN_APPLE, "God Apples"),
            new TrackedItem(Items.EXPERIENCE_BOTTLE, "XP Bottles"),
            new TrackedItem(Items.RESPAWN_ANCHOR, "Anchors")
    );

    private long lastUpdateTime = 0;

    public CrystalPVPElement() {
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
        float titleHeight = showTitle.getValue() ? HUDFont.getFontHeight(title) + titlePadding * 2 + 2 : 0;

        float contentHeight = visibleCount * rowHeightValue;
        float height = titleHeight + contentHeight + 6;
        float width = 0;

        if (showTitle.getValue()) {
            width = Math.max(width, HUDFont.getStringWidth(title) + 16);
        }

        for (TrackedItem item : trackedItems) {
            String text = item.name;
            if (showCount.getValue()) {
                text += ": " + item.count;
            }
            width = Math.max(width, rowHeightValue + 4 + HUDFont.getStringWidth(text) + 8);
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

        if (showBackground.getValue()) {
            RenderUtil.drawHUDElement(
                    matrices,
                    x, y,
                    width, height,
                    cornerRadius.getValue().floatValue(),
                    backgroundColor.getValue().getAlpha() / 255.0f
            );
        }

        float rowHeightValue = rowHeight.getValue().floatValue();
        float currentY = y + 3;

        if (showTitle.getValue()) {
            float titleWidth = HUDFont.getStringWidth(title);
            float titleX = x + (width - titleWidth) / 2;
            float titleY = currentY + titlePadding;

            HUDFont.drawString(matrices, title, titleX, titleY, titleColor.getValue().getRGB());

            float lineY = titleY + HUDFont.getFontHeight(title) + 1;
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

        if (!hasVisibleItems && !showTitle.getValue()) {
            String noItems = "No resources";
            float noItemsWidth = HUDFont.getStringWidth(noItems);
            float noItemsX = x + (width - noItemsWidth) / 2;
            float noItemsY = y + (height - HUDFont.getFontHeight(noItems)) / 2;

            HUDFont.drawString(matrices, noItems, noItemsX, noItemsY,
                    new Color(textColor.getValue().getRed(), textColor.getValue().getGreen(),
                            textColor.getValue().getBlue(), textColor.getValue().getAlpha() / 2).getRGB());
        }

        for (TrackedItem item : trackedItems) {
            float animFactor = item.getAnimationFactor();

            if (animFactor <= 0 && item.count <= 0) continue;

            float alpha = animFactor;
            float offsetX = (1.0f - animFactor) * width;

            String text = item.name;
            if (showCount.getValue()) {
                text += ": " + item.count;
            }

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

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1f, 1f, 1f, alpha);

            DrawContext itemContext = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
            itemContext.drawItem(item.itemStack, (int)itemX, (int)itemY);

            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.disableBlend();

            HUDFont.drawString(matrices, text, x + rowHeightValue + 6, currentY + (rowHeightValue - HUDFont.getFontHeight(text)) / 2, renderedColor.getRGB());

            matrices.pop();

            currentY += rowHeightValue;
        }
    }
}