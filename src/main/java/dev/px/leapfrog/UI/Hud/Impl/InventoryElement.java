package dev.px.  leapfrog.UI.  Hud.  Impl;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.  Leapfrog;
import dev.px.leapfrog.  Setting. Impl.*;
import dev.px.leapfrog.UI.Hud.API.DummyRenderer;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.  Util.Math.Vector.  Immutable.  Vec2d;
import dev.px.leapfrog. Util.  Render.NanoVG. NanoVGRenderer;
import dev.px.leapfrog.Util.  Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.  minecraft.item.Items;

import java.awt.  Color;

/**
 * HUD Element that displays the player's inventory (excluding hotbar)
 * Features extensive background customization
 *
 * @author biggiemedium
 * @since 2026-01-06
 */
@Element.  ElementInterface(
        name = "Inventory",
        description = "Displays your inventory items",
        x = 100,
        y = 100
)
public class InventoryElement extends Element implements DummyRenderer {


    private final BooleanSetting showHotbar = new BooleanSetting("Show Hotbar", this, false);

    // Layout settings
    private final NumberSetting itemSpacing = new NumberSetting("Item Spacing", this, 2, 0, 8, 1);
    private final NumberSetting padding = new NumberSetting("Padding", this, 4, 0, 12, 1);

    // Item display settings
    private final BooleanSetting showItemCount = new BooleanSetting("Show Item Count", this, true);
    private final BooleanSetting showDurability = new BooleanSetting("Show Durability", this, true);
    private final BooleanSetting showEmptySlots = new BooleanSetting("Show Empty Slots", this, false);

    // Background settings
    private final BooleanSetting customBackground = new BooleanSetting("Custom Background", this, false);
    private final BooleanSetting perSlotBackground = new BooleanSetting("Per Slot Background", this, true,
            () -> !  customBackground.getValue());
    private final BooleanSetting slotBorders = new BooleanSetting("Slot Borders", this, false);
    private final ColorSetting slotBorderColor = new ColorSetting("Border Color", this,
            new Color(100, 100, 100, 150), () -> !slotBorders.getValue());
    private final NumberSetting slotBorderWidth = new NumberSetting("Border Width", this, 1.0, 0.5, 3.0, 1,
            () -> !slotBorders.getValue());

    // Title settings
    private final BooleanSetting showTitle = new BooleanSetting("Show Title", this, true);
    private final ColorSetting titleColor = new ColorSetting("Title Color", this, new Color(255, 255, 255, 255),
            () -> !showTitle.getValue());

    // Layout constants
    private static final int VANILLA_SLOT_SIZE = 16;
    private static final int INVENTORY_ROWS = 3;
    private static final int HOTBAR_ROWS = 1;
    private static final int INVENTORY_COLUMNS = 9;

    // Dummy inventory for preview
    private static final ItemStack[] DUMMY_INVENTORY = createDummyInventory();
    private static final ItemStack[] DUMMY_HOTBAR = createDummyHotbar();

    private String title = "Inventory";

    public InventoryElement() {
        super();
        updateSize();
    }

    /**
     * Create a dummy inventory with various items for preview
     */
    private static ItemStack[] createDummyInventory() {
        ItemStack[] dummy = new ItemStack[27]; // 3 rows * 9 columns

        // Fill with sample items
        dummy[0] = new ItemStack(Items.DIAMOND_SWORD);
        dummy[1] = new ItemStack(Items.  GOLDEN_APPLE, 16);
        dummy[2] = new ItemStack(Items.  ENDER_PEARL, 12);
        dummy[3] = new ItemStack(Items.OBSIDIAN, 64);
        dummy[4] = new ItemStack(Items.COBBLESTONE, 64);
        dummy[5] = ItemStack.EMPTY;
        dummy[6] = new ItemStack(Items. WATER_BUCKET);
        dummy[7] = new ItemStack(Items.BOW);
        dummy[8] = new ItemStack(Items.  ARROW, 32);

        dummy[9] = new ItemStack(Items.IRON_PICKAXE);
        dummy[10] = new ItemStack(Items.  IRON_AXE);
        dummy[11] = new ItemStack(Items. IRON_SHOVEL);
        dummy[12] = ItemStack.EMPTY;
        dummy[13] = new ItemStack(Items. CRAFTING_TABLE);
        dummy[14] = new ItemStack(Items. FURNACE);
        dummy[15] = ItemStack.EMPTY;
        dummy[16] = new ItemStack(Items. TORCH, 48);
        dummy[17] = new ItemStack(Items.COOKED_BEEF, 24);

        dummy[18] = new ItemStack(Items.DIAMOND, 5);
        dummy[19] = new ItemStack(Items.IRON_INGOT, 16);
        dummy[20] = new ItemStack(Items.GOLD_INGOT, 8);
        dummy[21] = ItemStack.EMPTY;
        dummy[22] = ItemStack.EMPTY;
        dummy[23] = new ItemStack(Items.REDSTONE, 32);
        dummy[24] = new ItemStack(Items.LAPIS_LAZULI, 12);
        dummy[25] = ItemStack.EMPTY;
        dummy[26] = new ItemStack(Items.EMERALD, 3);

        // Apply some durability to tools
        if (dummy[0] != null && dummy[0].isDamageable()) dummy[0].setDamage(dummy[0].getMaxDamage() / 4);
        if (dummy[7] != null && dummy[7].  isDamageable()) dummy[7].setDamage(dummy[7]. getMaxDamage() / 2);
        if (dummy[9] != null && dummy[9].  isDamageable()) dummy[9].setDamage(dummy[9].getMaxDamage() * 2 / 3);

        return dummy;
    }

    /**
     * Create a dummy hotbar with various items
     */
    private static ItemStack[] createDummyHotbar() {
        ItemStack[] dummy = new ItemStack[9];

        dummy[0] = new ItemStack(Items.NETHERITE_SWORD);
        dummy[1] = new ItemStack(Items.END_CRYSTAL, 64);
        dummy[2] = new ItemStack(Items.GOLDEN_APPLE, 64);
        dummy[3] = new ItemStack(Items.EXPERIENCE_BOTTLE, 64);
        dummy[4] = new ItemStack(Items.OBSIDIAN, 64);
        dummy[5] = new ItemStack(Items.TOTEM_OF_UNDYING);
        dummy[6] = new ItemStack(Items.  ENDER_PEARL, 16);
        dummy[7] = ItemStack.EMPTY;
        dummy[8] = ItemStack.EMPTY;

        if (dummy[0] != null && dummy[0].isDamageable()) dummy[0].setDamage(dummy[0].getMaxDamage() / 10);

        return dummy;
    }

    /**
     * Update element size based on current settings - FULL MODE ONLY
     */
    private void updateSize() {
        float spacingValue = itemSpacing.getValue().floatValue();
        float paddingValue = padding.getValue().floatValue();

        // Always use full size
        float slotSize = VANILLA_SLOT_SIZE;

        int totalRows = INVENTORY_ROWS + (showHotbar.getValue() ? HOTBAR_ROWS : 0);

        // Calculate dimensions
        float width = (INVENTORY_COLUMNS * slotSize) + ((INVENTORY_COLUMNS - 1) * spacingValue) + (paddingValue * 2);
        float height = (totalRows * slotSize) + ((totalRows - 1) * spacingValue) + (paddingValue * 2);

        // Add extra spacing between inventory and hotbar if showing hotbar
        if (showHotbar.getValue()) {
            height += spacingValue * 2;
        }

        // Add title height if enabled
        if (showTitle.getValue()) {
            float titleHeight = getTextHeight(title);
            height += titleHeight + (paddingValue * 0.5f);
        }

        setSize(new Vec2d(width, height));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (mc.player == null) return;

        updateSize();
        renderInventory(matrices, false);
    }

    @Override
    public void renderDummy(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        updateSize();
        renderInventory(matrices, true);
    }

    @Override
    public boolean shouldRenderDummy() {
        return true;
    }

    /**
     * Core inventory rendering logic
     */
    private void renderInventory(MatrixStack matrices, boolean isDummy) {
        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        float spacingValue = itemSpacing.getValue().floatValue();
        float paddingValue = padding.getValue().floatValue();

        // Always use full size - remove compact mode logic
        float slotSize = VANILLA_SLOT_SIZE;

        float currentY = y;

        // STEP 1: Render main background FIRST if using custom background
        if (customBackground. getValue()) {
            renderBackground(matrices, x, y, width, height);
        }

        // STEP 2: Render title if enabled
        if (showTitle.getValue()) {
            float titleHeight = getTextHeight(title);
            float titleWidth = getTextWidth(title);
            float titleX = x + (width - titleWidth) / 2;
            float titleY = currentY + paddingValue;

            renderText(matrices, title, titleX, titleY, titleColor. getValue().getRGB());

            currentY += titleHeight + (paddingValue * 0.5f);

            // Draw separator line
            RenderUtil.drawLine(
                    matrices,
                    x + width * 0.1f, currentY,
                    x + width * 0.9f, currentY,
                    1.0f,
                    new Color(titleColor.getValue().getRed(),
                            titleColor.getValue().getGreen(),
                            titleColor.getValue().getBlue(),
                            titleColor.getValue().getAlpha() / 2).getRGB()
        );

            currentY += paddingValue * 0.5f;
        }

        // Get inventory items
        ItemStack[] inventory = isDummy ?  DUMMY_INVENTORY : getRealInventory();
        ItemStack[] hotbar = isDummy ?  DUMMY_HOTBAR : getRealHotbar();

        // STEP 3: Render slot backgrounds and borders BEFORE items
        float startX = x + paddingValue;
        float startY = currentY + paddingValue;

        // Render main inventory backgrounds (3 rows)
        for (int row = 0; row < INVENTORY_ROWS; row++) {
            for (int col = 0; col < INVENTORY_COLUMNS; col++) {
                int index = row * INVENTORY_COLUMNS + col;
                ItemStack stack = (index < inventory.length) ? inventory[index] : ItemStack. EMPTY;

                float slotX = startX + (col * (slotSize + spacingValue));
                float slotY = startY + (row * (slotSize + spacingValue));

                renderSlotBackground(matrices, stack, slotX, slotY, slotSize);
            }
        }

        // Render hotbar backgrounds if enabled
        if (showHotbar.getValue()) {
            float hotbarY = startY + (INVENTORY_ROWS * (slotSize + spacingValue)) + spacingValue * 2;

            for (int col = 0; col < INVENTORY_COLUMNS; col++) {
                ItemStack stack = (col < hotbar.length) ? hotbar[col] : ItemStack.EMPTY;
                float slotX = startX + (col * (slotSize + spacingValue));

                renderSlotBackground(matrices, stack, slotX, hotbarY, slotSize);
            }
        }

        // STEP 4: Render items ON TOP of backgrounds
        DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());

        // Render main inventory items (3 rows)
        for (int row = 0; row < INVENTORY_ROWS; row++) {
            for (int col = 0; col < INVENTORY_COLUMNS; col++) {
                int index = row * INVENTORY_COLUMNS + col;
                ItemStack stack = (index < inventory. length) ? inventory[index] :  ItemStack.EMPTY;

                float slotX = startX + (col * (slotSize + spacingValue));
                float slotY = startY + (row * (slotSize + spacingValue));

                renderInventoryItem(matrices, context, stack, slotX, slotY, slotSize);
            }
        }

        // Render hotbar items if enabled
        if (showHotbar. getValue()) {
            float hotbarY = startY + (INVENTORY_ROWS * (slotSize + spacingValue)) + spacingValue * 2;

            for (int col = 0; col < INVENTORY_COLUMNS; col++) {
                ItemStack stack = (col < hotbar.length) ? hotbar[col] : ItemStack.EMPTY;
                float slotX = startX + (col * (slotSize + spacingValue));

                renderInventoryItem(matrices, context, stack, slotX, hotbarY, slotSize);
            }
        }
    }

    /**
     * Render slot background and borders
     */
    private void renderSlotBackground(MatrixStack matrices, ItemStack stack, float slotX, float slotY, float slotSize) {
        // Always render slot background if per-slot backgrounds enabled (regardless of empty/full)
        if (perSlotBackground.getValue() && ! customBackground.getValue()) {
            renderSlotBackgroundOnly(matrices, slotX, slotY, slotSize);
        }

        // Render slot border if enabled
        if (slotBorders.getValue()) {
            renderSlotBorder(matrices, slotX, slotY, slotSize);
        }

        // Render empty slot indicator if slot is empty AND showEmptySlots is enabled
        if (stack.  isEmpty() && showEmptySlots.getValue()) {
            renderEmptySlot(matrices, slotX, slotY, slotSize);
        }
    }

    /**
     * Render background for a single slot
     */
    private void renderSlotBackgroundOnly(MatrixStack matrices, float x, float y, float size) {
        BackgroundSettings settings = BackgroundManager.getElementBackgroundSettings();

        if (!  settings.enabled) {
            // Fallback to simple dark background
            RenderUtil.drawRect(matrices, x, y, x + size, y + size,
                    new Color(0, 0, 0, 100).getRGB());
            return;
        }

        // Use smaller radius for individual slots
        float slotRadius = Math.min(settings.radius, size * 0.2f);

        switch (settings.type) {
            case NONE:
                break;

            case HUD_SHADER:
                RenderUtil.drawHUDElement(matrices, x, y, size, size, slotRadius, settings.alpha);
                break;

            case BLURRY:
                RenderUtil.drawRoundedBlur(matrices, x, y, size, size, slotRadius,
                        new Color(26, 26, 26), settings.blurStrength, settings.alpha / 255.0f);
                break;

            case GLASS:
                renderGlassSlotBackground(x, y, size, slotRadius, settings.alpha / 255.0f);
                break;

            case OUTLINED:
                renderOutlinedSlotBackground(x, y, size, slotRadius, settings.alpha / 255.0f, settings.outlineWidth);
                break;
        }
    }

    /**
     * Render glass-style slot background
     */
    private void renderGlassSlotBackground(float x, float y, float size, float radius, float alpha) {
        if (Leapfrog.  NANOVG == null || ! Leapfrog. NANOVG.isInitialized()) {
            return;
        }

        Leapfrog.NANOVG.saveState();

        try {
            long vg = Leapfrog.  NANOVG.getContext();

            // Main glass background
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, size, size, radius);

            Color glassBase = new Color(255, 255, 255, (int)(alpha * 0.1f * 255));
            NanoVGRenderer.setFillColor(vg, glassBase);
            NanoVGRenderer.  fill(vg);

            // Subtle border
            NanoVGRenderer.  beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, size, size, radius);

            Color borderColor = new Color(255, 255, 255, (int)(alpha * 0.15f * 255));
            NanoVGRenderer.setStrokeColor(vg, borderColor);
            NanoVGRenderer.setStrokeWidth(vg, 0.5f);
            NanoVGRenderer.stroke(vg);

        } finally {
            Leapfrog. NANOVG.  restoreState();
        }
    }

    /**
     * Render outlined slot background
     */
    private void renderOutlinedSlotBackground(float x, float y, float size, float radius, float alpha, float outlineWidth) {
        if (Leapfrog.  NANOVG == null || !  Leapfrog. NANOVG.isInitialized()) {
            return;
        }

        Leapfrog.  NANOVG.saveState();

        try {
            Color outlineColor = new Color(255, 255, 255, (int)(alpha * 180));

            Leapfrog.NANOVG.drawRoundedRectOutline(
                    x, y, size, size, radius, outlineColor, Math.max(0.5f, outlineWidth * 0.5f)
            );

        } finally {
            Leapfrog.  NANOVG.restoreState();
        }
    }

    /**
     * Render slot border
     */
    private void renderSlotBorder(MatrixStack matrices, float x, float y, float size) {
        if (Leapfrog.  NANOVG == null || !  Leapfrog. NANOVG.isInitialized()) {
            return;
        }

        Leapfrog. NANOVG.saveState();

        try {
            float borderWidth = slotBorderWidth.getValue().floatValue();
            Leapfrog.NANOVG.drawRoundedRectOutline(
                    x, y, size, size, 2.0f, slotBorderColor.getValue(), borderWidth
            );

        } finally {
            Leapfrog. NANOVG.restoreState();
        }
    }

    /**
     * Render a single inventory item - FULL MODE ONLY
     */
    private void renderInventoryItem(MatrixStack matrices, DrawContext context, ItemStack stack,
                                     float slotX, float slotY, float slotSize) {
        if (stack. isEmpty()) return;

        // Set up render state
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        try {
            // Always use full size - direct rendering with centering
            float itemOffset = (slotSize - VANILLA_SLOT_SIZE) / 2;
            int itemX = Math.round(slotX + itemOffset);
            int itemY = Math.round(slotY + itemOffset);

            context.drawItem(stack, itemX, itemY);

            // Render overlays if enabled
            if ((showItemCount.getValue() && stack.getCount() > 1) ||
                    (showDurability.getValue() && stack.isDamageable())) {

                String countText = (showItemCount.getValue() && stack.getCount() > 1) ?
                        String.valueOf(stack.getCount()) : null;

                context.drawItemInSlot(mc.textRenderer, stack, itemX, itemY, countText);
            }

        } catch (Exception e) {
            // Graceful degradation - simplified rendering
            try {
                float itemOffset = (slotSize - VANILLA_SLOT_SIZE) / 2;
                context.drawItem(stack, Math. round(slotX + itemOffset), Math.round(slotY + itemOffset));
            } catch (Exception ignored) {
                // Skip if rendering fails completely
            }
        } finally {
            // Always restore render state
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.disableBlend();
        }
    }

    /**
     * Render empty slot indicator - FIXED TO BE MORE VISIBLE
     */
    private void renderEmptySlot(MatrixStack matrices, float x, float y, float size) {
        float centerX = x + size / 2;
        float centerY = y + size / 2;
        float dotSize = Math.max(1.0f, size * 0.1f);

        // Draw a subtle dot to indicate empty slot
        Color emptyColor = new Color(150, 150, 150, 120);

        // Use NanoVG for better rendering if available
        if (Leapfrog.NANOVG != null && Leapfrog.  NANOVG.isInitialized()) {
            Leapfrog.NANOVG. saveState();
            try {
                Leapfrog. NANOVG.drawCircle(centerX, centerY, dotSize, emptyColor);
            } finally {
                Leapfrog.NANOVG.restoreState();
            }
        } else {
            // Fallback to simple rect
            RenderUtil.drawRect(matrices,
                    centerX - dotSize, centerY - dotSize,
                    centerX + dotSize, centerY + dotSize,
                    emptyColor.getRGB());
        }
    }

    /**
     * Get real inventory from player (slots 9-35, excluding hotbar) with null safety
     */
    private ItemStack[] getRealInventory() {
        if (mc.player == null || mc.player.getInventory() == null) {
            return new ItemStack[27];
        }

        ItemStack[] inventory = new ItemStack[27];

        for (int i = 0; i < 27; i++) {
            try {
                // Slots 9-35 in player inventory are the main inventory (excluding hotbar 0-8)
                ItemStack stack = mc.player.getInventory().getStack(i + 9);
                inventory[i] = (stack != null) ? stack : ItemStack.EMPTY;
            } catch (Exception e) {
                inventory[i] = ItemStack.EMPTY;
            }
        }

        return inventory;
    }

    /**
     * Get real hotbar from player (slots 0-8) with null safety
     */
    private ItemStack[] getRealHotbar() {
        if (mc.player == null || mc.player.getInventory() == null) {
            return new ItemStack[9];
        }

        ItemStack[] hotbar = new ItemStack[9];

        for (int i = 0; i < 9; i++) {
            try {
                ItemStack stack = mc.player. getInventory().getStack(i);
                hotbar[i] = (stack != null) ? stack : ItemStack.EMPTY;
            } catch (Exception e) {
                hotbar[i] = ItemStack.EMPTY;
            }
        }

        return hotbar;
    }
}