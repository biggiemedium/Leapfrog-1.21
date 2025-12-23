package dev.px.leapfrog. UI. Hud. Impl;

import dev.px.leapfrog.Setting. Impl.*;
import dev.px.leapfrog.UI.Hud.API. DummyRenderer;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog. Util.Math. Vector. Immutable. Vec2d;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft. item.Items;

import java.awt. Color;

/**
 * HUD Element that displays the player's armor with durability information
 * Refactored for the new Element system with separated concerns
 *
 * @author PX
 * @since 2025-06-27
 */
@Element.ElementInterface(
        name = "Armor",
        description = "Displays armor items and durability",
        x = 5,
        y = 50
)
public class ArmorElement extends Element implements DummyRenderer {

    // Background settings
    private final BooleanSetting noBackground = new BooleanSetting("No Background", this, true);

    // Display settings
    private final ModeSetting displayMode = new ModeSetting("Direction", this)
            .add(new SubMode("Horizontal"), new SubMode("Vertical"))
            .setDefault("Horizontal");

    // Item settings
    private final BooleanSetting showDurabilityText = new BooleanSetting("Durability Text", this, true);
    private final BooleanSetting dynamicColors = new BooleanSetting("Dynamic Colors", this, true);
    private final ColorSetting textColor = new ColorSetting("Text Color", this, Color.WHITE, () -> dynamicColors.getValue());


    private final BooleanSetting showDurabilityBar = new BooleanSetting("Durability Bar", this, true);
    private final BooleanSetting showEmptySlots = new BooleanSetting("Empty Slots", this, false);
    private final BooleanSetting reverseOrder = new BooleanSetting("Reverse Order", this, false);
    private final NumberSetting itemSpacing = new NumberSetting("Item Spacing", this, 18, 15, 20, 1);


    // Layout constants
    private static final float PADDING = 2.0f;
    private static final float TEXT_OFFSET = 1.0f;
    private static final int ITEM_SIZE = 16; // Standard Minecraft item size

    // Cached values for performance
    private Vec2d lastCalculatedSize = new Vec2d(0, 0);
    private boolean sizeNeedsUpdate = true;
    private boolean isCurrentlyRenderingDummy = false; // Track rendering state

    // Dummy armor items for GUI preview
    private static final ItemStack[] DUMMY_ARMOR = {
            new ItemStack(Items.DIAMOND_HELMET),
            new ItemStack(Items.DIAMOND_CHESTPLATE),
            new ItemStack(Items.DIAMOND_LEGGINGS),
            new ItemStack(Items.DIAMOND_BOOTS)
    };

    // Dummy durability percentages for realistic preview
    private static final float[] DUMMY_DURABILITY = {0.95f, 0.85f, 0.55f, 0.25f};

    public ArmorElement() {
        super();

        updateSize();
    }

    /**
     * Mark size for recalculation on next render
     */
    private void markSizeForUpdate() {
        sizeNeedsUpdate = true;
    }

    /**
     * Update the element size based on current settings
     */
    private void updateSize() {
        if (! sizeNeedsUpdate && lastCalculatedSize.x > 0) {
            return;
        }

        float spacingValue = Math.max(16, Math.min(32, itemSpacing.getValue().floatValue()));
        boolean isHorizontal = "Horizontal".equals(displayMode. getValue().getName());

        float width, height;
        int visibleSlots = getVisibleSlotCount();

        if (visibleSlots == 0) {
            width = height = ITEM_SIZE; // Just item size when no armor
        } else if (isHorizontal) {
            // Horizontal layout: items side by side
            width = (spacingValue * visibleSlots) - (spacingValue - ITEM_SIZE); // Last item doesn't need extra spacing

            // FIX 1: Height should only be ITEM_SIZE in horizontal mode
            // Don't add extra height for durability text - it overlaps the item
            height = ITEM_SIZE;
        } else {
            // Vertical layout: items stacked
            height = (spacingValue * visibleSlots) - (spacingValue - ITEM_SIZE); // Last item doesn't need extra spacing

            // FIX 2: Width calculation for vertical mode
            width = ITEM_SIZE;

            // Add space for durability text (extends width in vertical mode)
            if (showDurabilityText. getValue()) {
                float textWidth = getTextWidth("100%");
                width += textWidth + TEXT_OFFSET;
            }
        }

        // Add padding only if background is enabled
        if (! noBackground.getValue()) {
            width += PADDING * 2;
            height += PADDING * 2;
        }

        lastCalculatedSize = new Vec2d(width, height);
        setSize(lastCalculatedSize);
        sizeNeedsUpdate = false;
    }

    /**
     * Get the number of visible armor slots
     */
    private int getVisibleSlotCount() {
        if (showEmptySlots.getValue()) {
            return 4; // Always show all 4 slots
        }

        // Count non-empty armor pieces
        if (mc.player == null) return 4; // Default to 4 for dummy rendering

        int count = 0;
        for (int i = 0; i < 4; i++) {
            if (! mc.player.getInventory().getArmorStack(i).isEmpty()) {
                count++;
            }
        }
        return Math.max(1, count); // Always show at least 1 slot
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        // Only render if we're not currently rendering dummy content
        if (isCurrentlyRenderingDummy) return;

        if (mc.player == null) return;
        renderArmor(matrices, false);
    }

    @Override
    public void renderDummy(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        isCurrentlyRenderingDummy = true;
        try {
            renderArmor(matrices, true);
        } finally {
            isCurrentlyRenderingDummy = false;
        }
    }

    @Override
    public boolean shouldRenderDummy() {
        return true; // Always show dummy when in GUI mode
    }

    /**
     * Core rendering logic for both real and dummy armor
     */
    private void renderArmor(MatrixStack matrices, boolean isDummy) {
        updateSize();

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        // Only render background if not disabled
        if (!noBackground.getValue()) {
            renderBackground(matrices, x, y, width, height);
        }

        // Create DrawContext for item rendering
        DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());

        // Get armor items (real or dummy)
        ItemStack[] armorItems = isDummy ? getDummyArmor() : getRealArmor();

        if (armorItems == null) return;

        renderArmorItems(matrices, context, x, y, armorItems, isDummy);
    }

    /**
     * Get real armor from player inventory with null safety
     */
    private ItemStack[] getRealArmor() {
        if (mc.player == null || mc.player.getInventory() == null) {
            return null;
        }

        ItemStack[] armor = new ItemStack[4];

        // Get armor in the order: helmet, chestplate, leggings, boots
        // This matches how ThunderHack does it with . reversed()
        for (int i = 0; i < 4; i++) {
            try {
                armor[i] = mc.player.getInventory().getArmorStack(3 - i); // Reverse the order
                if (armor[i] == null) {
                    armor[i] = ItemStack.EMPTY;
                }
            } catch (Exception e) {
                armor[i] = ItemStack. EMPTY;
            }
        }
        return armor;
    }

    /**
     * Get dummy armor for GUI preview with simulated durability
     */
    private ItemStack[] getDummyArmor() {
        ItemStack[] dummyArmor = new ItemStack[4];

        for (int i = 0; i < 4; i++) {
            dummyArmor[i] = DUMMY_ARMOR[i]. copy();

            // Apply dummy durability
            if (dummyArmor[i]. isDamageable()) {
                int maxDamage = dummyArmor[i].getMaxDamage();
                int damage = (int)(maxDamage * (1.0f - DUMMY_DURABILITY[i]));
                dummyArmor[i].setDamage(Math.max(0, Math.min(maxDamage - 1, damage)));
            }
        }
        return dummyArmor;
    }

    /**
     * Render the armor items with all their details
     */
    private void renderArmorItems(MatrixStack matrices, DrawContext context, float x, float y, ItemStack[] armorItems, boolean isDummy) {
        float spacingValue = itemSpacing.getValue().floatValue();
        boolean isHorizontal = "Horizontal".equals(displayMode.getValue().getName());
        boolean isReversed = reverseOrder.getValue();

        // Calculate starting position (add padding if background is enabled)
        float startX = x + (noBackground.getValue() ? 0 : PADDING);
        float startY = y + (noBackground.getValue() ? 0 : PADDING);

        int visibleIndex = 0;
        for (int i = 0; i < 4; i++) {
            int armorIndex = isReversed ? 3 - i : i; // Handle reverse order
            ItemStack armorItem = armorItems[armorIndex];

            // Skip empty slots if not showing them
            if (armorItem.isEmpty() && !showEmptySlots. getValue()) {
                continue;
            }

            float itemX, itemY;

            if (isHorizontal) {
                itemX = startX + (visibleIndex * spacingValue);
                itemY = startY;
            } else {
                itemX = startX;
                itemY = startY + (visibleIndex * spacingValue);
            }

            // Render the item itself
            renderArmorItem(matrices, context, armorItem, itemX, itemY, isHorizontal);

            visibleIndex++;
        }
    }

    /**
     * Render a single armor item with durability information
     */
    private void renderArmorItem(MatrixStack matrices, DrawContext context, ItemStack item,
                                 float itemX, float itemY, boolean isHorizontal) {

        // Draw the item icon
        if (! item.isEmpty()) {
            // Draw the item using DrawContext like ThunderHack does
            context.drawItem(item, (int)itemX, (int)itemY);

            // Draw vanilla durability bar if enabled
            if (showDurabilityBar.getValue() && item.isDamageable()) {
                context.drawItemInSlot(mc.textRenderer, item, (int)itemX, (int)itemY);
            }
        } else if (showEmptySlots.getValue()) {
            // Draw empty slot background with slight transparency (only if main background is disabled)
            if (noBackground.getValue()) {
                renderTextBackground(matrices, itemX - 1, itemY - 1, ITEM_SIZE + 2, ITEM_SIZE + 2);
            }
        }

        // Draw durability text if enabled
        if (showDurabilityText.getValue() && !item.isEmpty() && item.isDamageable()) {
            renderDurabilityText(matrices, item, itemX, itemY, isHorizontal);
        }
    }

    /**
     * Render durability text with appropriate coloring and positioning
     */
    private void renderDurabilityText(MatrixStack matrices, ItemStack item,
                                      float itemX, float itemY, boolean isHorizontal) {

        int maxDurability = item.getMaxDamage();
        int damage = item.getDamage();
        int durability = maxDurability - damage;
        float durabilityPercent = Math.max(0, Math.min(1, (float) durability / maxDurability));

        // Get appropriate text color
        Color textColorValue = dynamicColors.getValue() ?
                getDurabilityColor(durabilityPercent) : textColor.getValue();

        String durabilityText = Math.round(durabilityPercent * 100) + "%";

        float textWidth = getTextWidth(durabilityText);
        float textHeight = getTextHeight(durabilityText);
        float textX, textY;

        if (isHorizontal) {
            // Center text below item (overlapping within the item bounds)
            textX = itemX + (ITEM_SIZE - textWidth) / 2;
            textY = itemY + ITEM_SIZE - textHeight; // Position at bottom of item
        } else {
            // Place text to the right of item
            textX = itemX + ITEM_SIZE + TEXT_OFFSET;
            textY = itemY + (ITEM_SIZE - textHeight) / 2;
        }

        // Draw text with shadow for better readability
        renderText(matrices, durabilityText, textX + 0.5f, textY + 0.5f,
                new Color(0, 0, 0, 128).getRGB());
        renderText(matrices, durabilityText, textX, textY, textColorValue. getRGB());
    }

    /**
     * Get appropriate color based on durability percentage
     */
    private Color getDurabilityColor(float durabilityPercent) {
        if (durabilityPercent <= 0.1f) {
            return new Color(255, 32, 32); // Bright red for critical durability
        } else if (durabilityPercent <= 0.25f) {
            return new Color(255, 64, 64); // Red for very low durability
        } else if (durabilityPercent <= 0.5f) {
            return new Color(255, 165, 0); // Orange for low durability
        } else if (durabilityPercent <= 0.75f) {
            return new Color(255, 255, 64); // Yellow for medium durability
        } else {
            return new Color(64, 255, 64); // Green for good durability
        }
    }
}