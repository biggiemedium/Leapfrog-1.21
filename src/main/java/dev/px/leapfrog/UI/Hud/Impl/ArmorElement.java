package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Hud.API.DummyRenderer;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.awt.Color;

/**
 * HUD Element that displays the player's armor with durability information
 * Now supports dummy rendering for GUI preview
 *
 * @author PX
 * @since 2025-03-13
 */
@Element.ElementInterface(
        name = "Armor",
        description = "Displays armor items and durability",
        x = 5,
        y = 50
)
public class ArmorElement extends Element implements DummyRenderer {

    /** Display settings */
    private final ModeSetting displayMode = new ModeSetting("Direction", this)
            .add(new SubMode("Horizontal"), new SubMode("Vertical"))
            .setDefault("Horizontal");

    /** Item settings */
    private final BooleanSetting showDurabilityText = new BooleanSetting("Durability Text", this, true);
    private final BooleanSetting showDurabilityBar = new BooleanSetting("Durability Bar", this, true);
    private final BooleanSetting showEmptySlots = new BooleanSetting("Empty Slots", this, false);
    private final BooleanSetting reverseOrder = new BooleanSetting("Reverse Order", this, false);
    private final NumberSetting itemSize = new NumberSetting("Item Size", this, 18, 12, 32, 1);
    private final NumberSetting spacing = new NumberSetting("Spacing", this, 4, 0, 12, 1);

    /** Color settings */
    private final ColorSetting textColor = new ColorSetting("Text Color", this, Color.WHITE);

    /** Layout constants */
    private static final float PADDING = 6.0f;
    private static final float TEXT_OFFSET = 2.0f;
    private static final float DURABILITY_BAR_HEIGHT = 2.0f;

    /** Dummy armor items for GUI preview */
    private static final ItemStack[] DUMMY_ARMOR = {
            new ItemStack(Items.DIAMOND_BOOTS),
            new ItemStack(Items.DIAMOND_LEGGINGS),
            new ItemStack(Items.DIAMOND_CHESTPLATE),
            new ItemStack(Items.DIAMOND_HELMET)
    };

    public ArmorElement() {
        super();
        updateSize();
    }

    /**
     * Update the element size based on current settings
     */
    private void updateSize() {
        float itemSizeValue = itemSize.getValue().floatValue();
        float spacingValue = spacing.getValue().floatValue();
        boolean isHorizontal = displayMode.getValue().getName().equals("Horizontal");

        float width, height;

        if (isHorizontal) {
            // Horizontal layout: items side by side
            width = (itemSizeValue * 4) + (spacingValue * 3) + (PADDING * 2);
            height = itemSizeValue + (PADDING * 2);

            // Add space for durability text
            if (showDurabilityText.getValue()) {
                height += getTextHeight("100%") + TEXT_OFFSET;
            }

            // Add space for durability bar
            if (showDurabilityBar.getValue()) {
                height += DURABILITY_BAR_HEIGHT + 1;
            }
        } else {
            // Vertical layout: items stacked
            width = itemSizeValue + (PADDING * 2);
            height = (itemSizeValue * 4) + (spacingValue * 3) + (PADDING * 2);

            // Add space for durability text (extends width in vertical mode)
            if (showDurabilityText.getValue()) {
                float textWidth = getTextWidth("100%");
                width += textWidth + TEXT_OFFSET * 2;
            }
        }

        setSize(new Vec2d(width, height));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (mc.player == null) return;
        renderArmor(matrices, false);
    }

    @Override
    public void renderDummy(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        renderArmor(matrices, true);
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

        // Use global background system
        renderBackground(matrices, x, y, width, height);

        // Get armor items (real or dummy)
        ItemStack[] armorItems = isDummy ? getDummyArmor() : getRealArmor();

        renderArmorItems(matrices, x, y, armorItems, isDummy);
    }

    /**
     * Get real armor from player inventory
     */
    private ItemStack[] getRealArmor() {
        ItemStack[] armor = new ItemStack[4];
        for (int i = 0; i < 4; i++) {
            armor[i] = mc.player.getInventory().getArmorStack(i);
        }
        return armor;
    }

    /**
     * Get dummy armor for GUI preview with simulated durability
     */
    private ItemStack[] getDummyArmor() {
        ItemStack[] dummyArmor = new ItemStack[4];
        float[] durabilityPercentages = {0.25f, 0.55f, 0.85f, 0.95f}; // Various durability levels

        for (int i = 0; i < 4; i++) {
            dummyArmor[i] = DUMMY_ARMOR[i].copy();
            if (dummyArmor[i].isDamageable()) {
                int maxDamage = dummyArmor[i].getMaxDamage();
                int damage = (int)(maxDamage * (1.0f - durabilityPercentages[i]));
                dummyArmor[i].setDamage(damage);
            }
        }
        return dummyArmor;
    }

    /**
     * Render the armor items with all their details
     */
    private void renderArmorItems(MatrixStack matrices, float x, float y, ItemStack[] armorItems, boolean isDummy) {
        float itemSizeValue = itemSize.getValue().floatValue();
        float spacingValue = spacing.getValue().floatValue();
        boolean isHorizontal = displayMode.getValue().getName().equals("Horizontal");
        boolean isReversed = reverseOrder.getValue();

        DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());

        int visibleIndex = 0;
        for (int i = 0; i < 4; i++) {
            int armorIndex = isReversed ? i : 3 - i;
            ItemStack armorItem = armorItems[armorIndex];

            // Skip empty slots if not showing them
            if (armorItem.isEmpty() && !showEmptySlots.getValue()) {
                continue;
            }

            float itemX, itemY;

            if (isHorizontal) {
                itemX = x + PADDING + (visibleIndex * (itemSizeValue + spacingValue));
                itemY = y + PADDING;
            } else {
                itemX = x + PADDING;
                itemY = y + PADDING + (visibleIndex * (itemSizeValue + spacingValue));
            }

            // Render the item itself
            renderArmorItem(matrices, context, armorItem, itemX, itemY, itemSizeValue, isHorizontal);

            visibleIndex++;
        }

        RenderSystem.disableBlend();
    }

    /**
     * Render a single armor item with durability information
     */
    private void renderArmorItem(MatrixStack matrices, DrawContext context, ItemStack item,
                                 float itemX, float itemY, float itemSize, boolean isHorizontal) {

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // Draw the item icon
        if (!item.isEmpty()) {
            context.drawItem(item, (int)itemX, (int)itemY);

            // Draw vanilla durability bar if enabled
            if (showDurabilityBar.getValue() && item.isDamageable()) {
                context.drawItemInSlot(mc.textRenderer, item, (int)itemX, (int)itemY);
            }
        } else if (showEmptySlots.getValue()) {
            // Draw empty slot background
            renderBackground(matrices, itemX - 1, itemY - 1, itemSize + 2, itemSize + 2);
        }

        // Draw durability text if enabled
        if (showDurabilityText.getValue() && !item.isEmpty() && item.isDamageable()) {
            renderDurabilityText(matrices, item, itemX, itemY, itemSize, isHorizontal);
        }
    }

    /**
     * Render durability text with appropriate coloring
     */
    private void renderDurabilityText(MatrixStack matrices, ItemStack item,
                                      float itemX, float itemY, float itemSize, boolean isHorizontal) {

        int maxDurability = item.getMaxDamage();
        int damage = item.getDamage();
        int durability = maxDurability - damage;
        float durabilityPercent = (float) durability / maxDurability;

        // Color based on durability percentage
        Color textColorValue = getDurabilityColor(durabilityPercent);
        String durabilityText = Math.round(durabilityPercent * 100) + "%";

        float textWidth = getTextWidth(durabilityText);
        float textHeight = getTextHeight(durabilityText);
        float textX, textY;

        if (isHorizontal) {
            // Center text below item
            textX = itemX + (itemSize - textWidth) / 2;
            textY = itemY + itemSize + TEXT_OFFSET;
        } else {
            // Place text to the right of item
            textX = itemX + itemSize + TEXT_OFFSET;
            textY = itemY + (itemSize - textHeight) / 2;
        }

        // Draw text with shadow for better readability
        renderText(matrices, durabilityText, textX + 0.5f, textY + 0.5f,
                new Color(0, 0, 0, 100).getRGB());
        renderText(matrices, durabilityText, textX, textY, textColorValue.getRGB());
    }

    /**
     * Get appropriate color based on durability percentage
     */
    private Color getDurabilityColor(float durabilityPercent) {
        if (durabilityPercent <= 0.25f) {
            return new Color(255, 64, 64); // Red for critical durability
        } else if (durabilityPercent <= 0.5f) {
            return new Color(255, 168, 0); // Orange for low durability
        } else if (durabilityPercent <= 0.75f) {
            return new Color(255, 255, 64); // Yellow for medium durability
        } else {
            return textColor.getValue(); // Normal color for good durability
        }
    }

    @Override
    public boolean shouldRenderDummy() {
        return true; // Always show dummy when in GUI mode
    }
}