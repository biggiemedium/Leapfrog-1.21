package dev.px.leapfrog.UI. Hud. Impl;

import dev.px.leapfrog.Setting. Impl.*;
import dev.px.leapfrog.UI.Hud.API.DummyRenderer;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog. Util.Math. Vector. Immutable. Vec2d;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net. minecraft.item.Items;

import java.awt. Color;

/**
 * HUD Element that displays the player's armor with durability information
 * Refactored for the new Element system with separated concerns
 *
 * @author PX
 * @since 2025-06-27
 */
@Element. ElementInterface(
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
    private final BooleanSetting showDurabilityBar = new BooleanSetting("Durability Bar", this, true);
    private final BooleanSetting showEmptySlots = new BooleanSetting("Empty Slots", this, false);
    private final BooleanSetting reverseOrder = new BooleanSetting("Reverse Order", this, false);
    private final NumberSetting itemSpacing = new NumberSetting("Item Spacing", this, 18, 15, 20, 1);

    // Layout constants
    private static final float PADDING = 2.0f;
    private static final int ITEM_SIZE = 16; // Standard Minecraft item size

    // Cached values for performance
    private Vec2d lastCalculatedSize = new Vec2d(0, 0);
    private boolean sizeNeedsUpdate = true;
    private boolean isCurrentlyRenderingDummy = false; // Track rendering state

    // Track previous settings to detect changes
    private String previousDisplayMode = null;
    private Boolean previousNoBackground = null;
    private Number previousItemSpacing = null;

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
     * Check if any settings that affect size have changed
     */
    private boolean settingsChanged() {
        String currentMode = displayMode.getValue().getName();
        Boolean currentNoBackground = noBackground.getValue();
        Number currentSpacing = itemSpacing.getValue();

        boolean changed = !currentMode.equals(previousDisplayMode) ||
                !currentNoBackground.equals(previousNoBackground) ||
                ! currentSpacing.equals(previousItemSpacing);

        if (changed) {
            previousDisplayMode = currentMode;
            previousNoBackground = currentNoBackground;
            previousItemSpacing = currentSpacing;
            markSizeForUpdate();
        }

        return changed;
    }

    /**
     * Update the element size based on current settings
     */
    private void updateSize() {
        // Always check if settings changed
        settingsChanged();

        if (!sizeNeedsUpdate && lastCalculatedSize.x > 0) {
            return;
        }

        float spacingValue = itemSpacing.getValue().floatValue();
        boolean isHorizontal = "Horizontal".equals(displayMode. getValue().getName());

        float width, height;
        int visibleSlots = getVisibleSlotCount();

        if (visibleSlots == 0) {
            width = height = ITEM_SIZE;
        } else if (isHorizontal) {
            // Width = (slots - 1) * spacing + ITEM_SIZE
            width = ((visibleSlots - 1) * spacingValue) + ITEM_SIZE;
            height = ITEM_SIZE;
        } else {
            // Vertical layout
            // Height = (slots - 1) * spacing + ITEM_SIZE
            height = ((visibleSlots - 1) * spacingValue) + ITEM_SIZE;
            width = ITEM_SIZE;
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
        if (!noBackground. getValue()) {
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

        // Get armor in the order:  helmet, chestplate, leggings, boots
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
                dummyArmor[i]. setDamage(Math.max(0, Math.min(maxDamage - 1, damage)));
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
            renderArmorItem(matrices, context, armorItem, itemX, itemY);

            visibleIndex++;
        }
    }

    /**
     * Render a single armor item with durability bar
     */
    private void renderArmorItem(MatrixStack matrices, DrawContext context, ItemStack item,
                                 float itemX, float itemY) {

        // Draw the item icon
        if (! item.isEmpty()) {
            // Draw the item using DrawContext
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
    }
}