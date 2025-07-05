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
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.entity.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

import java.awt.Color;
import java.util.*;

@Element.ElementInterface(name = "Storage", description = "Shows storage containers near player", x = 50, y = 100)
public class StorageElement extends Element {

    // Display mode settings
    private final ModeSetting displayMode = new ModeSetting("Display Mode", this)
            .add(new SubMode("Compact"))
            .add(new SubMode("Detailed"))
            .add(new SubMode("Icon Only"))
            .setDefault("Compact");

    // General settings
    private final NumberSetting rowHeight = new NumberSetting("Row Height", this, 16, 15, 24, 1,
            () -> displayMode.getValue().getName().equals("Icon Only"));
    private final NumberSetting iconSize = new NumberSetting("Icon Size", this, 16, 12, 24, 1);
    private final NumberSetting iconSpacing = new NumberSetting("Icon Spacing", this, 2, 0, 8, 1);
    private final NumberSetting scanRadius = new NumberSetting("Scan Radius", this, 75, 10, 150, 5);
    private final BooleanSetting showCount = new BooleanSetting("Show Count", this, true,
            () -> displayMode.getValue().getName().equals("Icon Only"));
    private final BooleanSetting showTitle = new BooleanSetting("Show Title", this, true);

    // Color settings
    private final ColorSetting titleColor = new ColorSetting("Title Color", this, new Color(200, 200, 200, 255));
    private final ColorSetting textColor = new ColorSetting("Text Color", this, new Color(255, 255, 255, 255));

    // Storage type settings
    private final BooleanSetting showShulkerBoxes = new BooleanSetting("Shulker Boxes", this, true);
    private final BooleanSetting showEnderChests = new BooleanSetting("Ender Chests", this, true);
    private final BooleanSetting showChests = new BooleanSetting("Chests", this, true);
    private final BooleanSetting showBarrels = new BooleanSetting("Barrels", this, true);
    private final BooleanSetting showHoppers = new BooleanSetting("Hoppers", this, false);
    private final BooleanSetting showDroppers = new BooleanSetting("Droppers", this, false);
    private final BooleanSetting showDispensers = new BooleanSetting("Dispensers", this, false);
    private final BooleanSetting showFurnaces = new BooleanSetting("Furnaces", this, false);

    private final String title = "Storage";
    private final float titlePadding = 2f;

    private static class TrackedItem {
        final Item item;
        final String name;
        final String shortName;
        final BooleanSetting enabledSetting;
        int count;
        boolean visible;
        final Animation slideAnimation;
        ItemStack itemStack;

        public TrackedItem(Item item, String name, String shortName, BooleanSetting enabledSetting) {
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

        public boolean updateVisibility(boolean hadItems) {
            boolean hasItems = count > 0 && enabledSetting.getValue();

            if (hasItems != hadItems) {
                slideAnimation.setState(hasItems);
                visible = hasItems;
                return true;
            }

            return false;
        }

        public boolean isEnabled() {
            return enabledSetting.getValue();
        }
    }

    private final List<TrackedItem> trackedItems = Arrays.asList(
            new TrackedItem(Items.SHULKER_BOX, "Shulker Boxes", "Shulkers", showShulkerBoxes),
            new TrackedItem(Items.ENDER_CHEST, "Ender Chests", "E-Chests", showEnderChests),
            new TrackedItem(Items.CHEST, "Chests", "Chests", showChests),
            new TrackedItem(Items.BARREL, "Barrels", "Barrels", showBarrels),
            new TrackedItem(Items.HOPPER, "Hoppers", "Hoppers", showHoppers),
            new TrackedItem(Items.DROPPER, "Droppers", "Droppers", showDroppers),
            new TrackedItem(Items.DISPENSER, "Dispensers", "Dispensers", showDispensers),
            new TrackedItem(Items.FURNACE, "Furnaces", "Furnaces", showFurnaces)
    );

    private long lastUpdateTime = 0;

    public StorageElement() {
        super();
        updateSize();
    }

    // Storage scanning methods
    private static List<WorldChunk> getLoadedChunks() {
        List<WorldChunk> chunks = new ArrayList<>();
        int viewDist = mc.options.getViewDistance().getValue();
        for (int x = -viewDist; x <= viewDist; x++) {
            for (int z = -viewDist; z <= viewDist; z++) {
                WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(
                        (int) mc.player.getX() / 16 + x,
                        (int) mc.player.getZ() / 16 + z
                );
                if (chunk != null) chunks.add(chunk);
            }
        }
        return chunks;
    }

    private static List<BlockEntity> getBlockEntities() {
        List<BlockEntity> list = new ArrayList<>();
        for (WorldChunk chunk : getLoadedChunks()) {
            list.addAll(chunk.getBlockEntities().values());
        }
        return list;
    }

    private boolean withinRange(BlockEntity blockEntity) {
        double max = scanRadius.getValue().doubleValue();
        double maxSq = max * max;
        Vec3d target = Vec3d.ofCenter(blockEntity.getPos());
        return mc.player.squaredDistanceTo(target) <= maxSq;
    }

    private boolean checkStorage(BlockEntity blockEntity) {
        if (blockEntity instanceof ChestBlockEntity && showChests.getValue()) {
            return true;
        }
        if (blockEntity instanceof BarrelBlockEntity && showBarrels.getValue()) {
            return true;
        }
        if (blockEntity instanceof EnderChestBlockEntity && showEnderChests.getValue()) {
            return true;
        }
        if (blockEntity instanceof ShulkerBoxBlockEntity && showShulkerBoxes.getValue()) {
            return true;
        }
        if (blockEntity instanceof HopperBlockEntity && showHoppers.getValue()) {
            return true;
        }
        if (blockEntity instanceof DropperBlockEntity && showDroppers.getValue()) {
            return true;
        }
        if (blockEntity instanceof DispenserBlockEntity && showDispensers.getValue()) {
            return true;
        }
        if (blockEntity instanceof AbstractFurnaceBlockEntity && showFurnaces.getValue()) {
            return true;
        }
        return false;
    }

    private void updateStorageCounts() {
        if (mc.player == null) return;

        for (TrackedItem trackedItem : trackedItems) {
            boolean hadItems = trackedItem.count > 0;  // Store OLD state
            trackedItem.count = 0;

            // Scan all block entities and count this specific type
            for (BlockEntity blockEntity : getBlockEntities()) {
                if (blockEntity == null) continue;
                if (!withinRange(blockEntity)) continue;
                if (!checkStorage(blockEntity)) continue;

                // Count based on the trackedItem we're currently processing
                if (shouldCountForItem(blockEntity, trackedItem)) {
                    trackedItem.count++;
                }
            }

            trackedItem.updateVisibility(hadItems);  // Use OLD state for animation
        }
    }

    private boolean shouldCountForItem(BlockEntity blockEntity, TrackedItem trackedItem) {
        if (trackedItem.item == Items.CHEST && blockEntity instanceof ChestBlockEntity) return true;
        if (trackedItem.item == Items.BARREL && blockEntity instanceof BarrelBlockEntity) return true;
        if (trackedItem.item == Items.ENDER_CHEST && blockEntity instanceof EnderChestBlockEntity) return true;
        if (trackedItem.item == Items.SHULKER_BOX && blockEntity instanceof ShulkerBoxBlockEntity) return true;
        if (trackedItem.item == Items.HOPPER && blockEntity instanceof HopperBlockEntity) return true;
        if (trackedItem.item == Items.DROPPER && blockEntity instanceof DropperBlockEntity) return true;
        if (trackedItem.item == Items.DISPENSER && blockEntity instanceof DispenserBlockEntity) return true;
        if (trackedItem.item == Items.FURNACE && blockEntity instanceof AbstractFurnaceBlockEntity) return true;
        return false;
    }

    private void updateSize() {
        String mode = displayMode.getValue().getName();

        int visibleCount = 0;
        for (TrackedItem item : trackedItems) {
            if ((item.count > 0 || item.getAnimationFactor() > 0) && item.isEnabled()) {
                visibleCount++;
            }
        }

        visibleCount = Math.max(visibleCount, 1);

        float titleHeight = showTitle.getValue() ? getTextHeight(title) + titlePadding * 2 + 2 : 0;
        float width = 0;
        float height = titleHeight + 6;

        if (showTitle.getValue()) {
            width = Math.max(width, getTextWidth(title) + 16);
        }

        if ("Icon Only".equals(mode)) {
            // Icon only mode - arrange icons horizontally
            float iconSizeValue = iconSize.getValue().floatValue();
            float spacingValue = iconSpacing.getValue().floatValue();

            // For icon only mode, arrange horizontally
            width = Math.max(width, visibleCount * iconSizeValue + (visibleCount - 1) * spacingValue + 8);
            height += iconSizeValue;
        } else {
            // Text modes
            float rowHeightValue = rowHeight.getValue().floatValue();
            float contentHeight = visibleCount * rowHeightValue;
            height += contentHeight;

            for (TrackedItem item : trackedItems) {
                String text;
                if ("Compact".equals(mode)) {
                    text = item.shortName;
                } else {
                    text = item.name;
                }
                if (showCount.getValue()) {
                    text += ": " + item.count;
                }
                width = Math.max(width, rowHeightValue + 4 + getTextWidth(text) + 8);
            }

            width = Math.max(width, "Compact".equals(mode) ? 80 : 120);
        }

        setSize(new Vec2d(width, height));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime > 200) {
            updateStorageCounts();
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

        boolean hasVisibleItems = false;
        for (TrackedItem item : trackedItems) {
            if ((item.count > 0 || item.getAnimationFactor() > 0) && item.isEnabled()) {
                hasVisibleItems = true;
                break;
            }
        }

        // Render "no items" message
        if (!hasVisibleItems) {
            String noItems = "No nearby storage";
            float noItemsWidth = getTextWidth(noItems);
            float noItemsX = x + (width - noItemsWidth) / 2;
            float noItemsY = currentY;

            renderText(matrices, noItems, noItemsX, noItemsY,
                    new Color(textColor.getValue().getRed(), textColor.getValue().getGreen(),
                            textColor.getValue().getBlue(), textColor.getValue().getAlpha() / 2).getRGB());
            return;
        }

        String mode = displayMode.getValue().getName();

        if ("Icon Only".equals(mode)) {
            renderIconOnlyMode(matrices, x, currentY, width);
        } else {
            renderTextMode(matrices, x, currentY, mode);
        }
    }

    private void renderIconOnlyMode(MatrixStack matrices, float x, float currentY, float width) {
        float iconSizeValue = iconSize.getValue().floatValue();
        float spacingValue = iconSpacing.getValue().floatValue();

        float currentX = x + 4; // Start with some padding from the left

        // Render tracked items horizontally - EXACT SAME as text mode but horizontal
        for (TrackedItem item : trackedItems) {
            // Check animation factor first - SAME as text mode
            float animFactor = item.getAnimationFactor();

            if (animFactor <= 0 && item.count <= 0) continue;

            float alpha = animFactor;
            double offsetX = (1.0f - animFactor) * getSize().x;

            matrices.push();
            matrices.translate(offsetX, 0, 0);

            float itemX = currentX;
            float itemY = currentY;

            // Render item icon - EXACT SAME as text mode
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1f, 1f, 1f, alpha);

            DrawContext itemContext = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
            itemContext.drawItem(item.itemStack, (int)itemX, (int)itemY);

            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.disableBlend();

            // Optionally render count text next to icon
            if (showCount.getValue() && item.count > 0) {
                String countText = String.valueOf(item.count);

                Color renderedColor = new Color(
                        textColor.getValue().getRed(),
                        textColor.getValue().getGreen(),
                        textColor.getValue().getBlue(),
                        (int)(textColor.getValue().getAlpha() * alpha)
                );

                // Render count below the icon
                renderText(matrices, countText, itemX, itemY + iconSizeValue - 2, renderedColor.getRGB());
            }

            matrices.pop();

            // Move to next horizontal position
            currentX += iconSizeValue + spacingValue;
        }
    }

    private void renderTextMode(MatrixStack matrices, float x, float currentY, String mode) {
        float rowHeightValue = rowHeight.getValue().floatValue();

        // Render tracked items - FIXED: Use same pattern as CrystalPVPElement
        for (TrackedItem item : trackedItems) {
            // Check animation factor first like CrystalPVPElement does
            float animFactor = item.getAnimationFactor();

            if (animFactor <= 0 && item.count <= 0) continue;

            float alpha = animFactor;
            double offsetX = (1.0f - animFactor) * getSize().x;

            String text;
            if ("Compact".equals(mode)) {
                text = item.shortName;
            } else {
                text = item.name;
            }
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

            // Render item icon
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1f, 1f, 1f, alpha);

            DrawContext itemContext = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
            itemContext.drawItem(item.itemStack, (int)itemX, (int)itemY);

            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.disableBlend();

            // Render item text - FIXED: Use same positioning as CrystalPVPElement
            renderText(matrices, text, x + rowHeightValue + 6,
                    currentY + (rowHeightValue - getTextHeight(text)) / 2,
                    renderedColor.getRGB());

            matrices.pop();

            currentY += rowHeightValue;
        }
    }
}