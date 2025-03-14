package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.awt.Color;

/**
 * HUD Element that displays the player's armor with durability information
 *
 * @author biggiemedium
 * @since 2025-03-13
 */
@Element.ElementInterface(
        name = "Armor",
        description = "Displays armor items and durability",
        x = 5,
        y = 50,
        anchor = Anchor.BOTTOM_CENTER
)
public class ArmorElement extends Element {

    /** Display settings */
    private final BooleanSetting background = new BooleanSetting("Background", this, false);
    private final ModeSetting displayMode = new ModeSetting("Direction", this)
            .add(new SubMode("Horizontal"), new SubMode("Vertical"))
            .setDefault("Horizontal");

    /** Item settings */
    private final BooleanSetting showDurabilityText = new BooleanSetting("Durability Text", this, false);
    private final BooleanSetting showDurabilityBar = new BooleanSetting("Durability Bar", this, true);
    private final BooleanSetting showEmptySlots = new BooleanSetting("Empty Slots", this, false);
    private final BooleanSetting reverseOrder = new BooleanSetting("Reverse Order", this, false);
    private final NumberSetting itemSize = new NumberSetting("Item Size", this, 16, 12, 24, 1);
    private final NumberSetting spacing = new NumberSetting("Spacing", this, 2, 0, 10, 1);
    private final NumberSetting cornerRadius = new NumberSetting("Corner Radius", this, 4, 0, 10, 0.5f,
            () -> !background.getValue());

    /** Color settings */
    private final ColorSetting textColor = new ColorSetting("Text Color", this, Color.WHITE);
    private final ColorSetting backgroundColor = new ColorSetting("Background", this, new Color(20, 20, 20, 180),
            () -> !background.getValue());

    /** Layout constants */
    private static final float PADDING = 4.0f;
    private static final float TEXT_Y_OFFSET = 1.0f;

    /**
     * Create a new armor display element
     */
    public ArmorElement() {
        super();
        updateSize();
    }

    /**
     * Update the element size based on current settings and content
     */
    private void updateSize() {
        float itemSizeValue = itemSize.getValue().floatValue();
        float spacingValue = spacing.getValue().floatValue();

        if (displayMode.getValue().getName().equals("Horizontal")) {
            float width = (itemSizeValue * 4) + (spacingValue * 3) + (PADDING * 2);
            float height = itemSizeValue + (PADDING * 2);

            if (showDurabilityText.getValue()) {
                height += HUDFont.getFontHeight("100%") + TEXT_Y_OFFSET;
            }

            if (showDurabilityBar.getValue()) {
                height += 2;
            }

            setSize(new Vec2d(width, height));
        } else {
            float width = itemSizeValue + (PADDING * 2);
            float height = (itemSizeValue * 4) + (spacingValue * 3) + (PADDING * 2);

            if (showDurabilityText.getValue()) {
                width += Math.max(HUDFont.getStringWidth("100%"), width/2) + 2;
            }

            if (showDurabilityBar.getValue()) {
                width += 2;
            }

            setSize(new Vec2d(width, height));
        }
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (mc.player == null) return;

        updateSize();

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        // Draw background if enabled
        if (background.getValue()) {
            RenderUtil.drawHUDElement(
                    matrices,
                    x, y,
                    width, height,
                    cornerRadius.getValue().floatValue(),
                    backgroundColor.getValue().getAlpha() / 255.0f
            );
        }

        // Get armor items
        ItemStack[] armorItems = new ItemStack[4];
        for (int i = 0; i < 4; i++) {
            armorItems[i] = mc.player.getInventory().getArmorStack(i);
        }

        float itemSizeValue = itemSize.getValue().floatValue();
        float spacingValue = spacing.getValue().floatValue();
        boolean isHorizontal = displayMode.getValue().getName().equals("Horizontal");
        boolean isReversed = reverseOrder.getValue();

        // Setup DrawContext for rendering items and durability
        DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());

        // Render armor items
        for (int i = 0; i < 4; i++) {
            int armorIndex = isReversed ? i : 3 - i;
            ItemStack armorItem = armorItems[armorIndex];

            // Skip empty slots if configured
            if (armorItem.isEmpty() && !showEmptySlots.getValue()) {
                continue;
            }

            float itemX, itemY;

            if (isHorizontal) {
                itemX = x + PADDING + (i * (itemSizeValue + spacingValue));
                itemY = y + PADDING;
            } else {
                itemX = x + PADDING;
                itemY = y + PADDING + (i * (itemSizeValue + spacingValue));
            }

            // Draw the item
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            // Draw item with standard size
            context.drawItem(armorItem, (int)itemX, (int)itemY);

            // Draw item durability bar if enabled
            if (showDurabilityBar.getValue() && !armorItem.isEmpty() && armorItem.isDamageable()) {
                // Draw vanilla-style durability bar below the item
                context.drawItemInSlot(mc.textRenderer, armorItem, (int)itemX, (int)itemY);
            }

            // Draw durability text if enabled
            if (showDurabilityText.getValue() && !armorItem.isEmpty() && armorItem.isDamageable()) {
                int maxDurability = armorItem.getMaxDamage();
                int damage = armorItem.getDamage();
                int durability = maxDurability - damage;
                float durabilityPercent = (float) durability / maxDurability;

                // Color based on durability percentage
                Color textColorValue;
                if (durabilityPercent <= 0.3f) {
                    textColorValue = new Color(255, 64, 64); // Red for low durability
                } else if (durabilityPercent <= 0.6f) {
                    textColorValue = new Color(255, 168, 0); // Orange for medium durability
                } else {
                    textColorValue = textColor.getValue(); // Normal text color for good durability
                }

                String durabilityText = (int)(durabilityPercent * 100) + "%";
                float textWidth = FontUtil.regular12.getStringWidth(durabilityText);

                float textX, textY;

                if (isHorizontal) {
                    textX = itemX + (itemSizeValue - textWidth) / 2;
                    textY = itemY + itemSizeValue + 2 + TEXT_Y_OFFSET;
                } else {
                    textX = itemX + itemSizeValue + 4;
                    textY = itemY + (itemSizeValue - FontUtil.regular12.getFontHeight(durabilityText)) / 2;
                }

                // Draw text shadow for better readability
                FontUtil.regular12.drawString(
                        matrices,
                        durabilityText,
                        textX + 0.5f,
                        textY + 0.5f,
                        new Color(0, 0, 0, 180).getRGB()
                );

                // Draw durability text
                FontUtil.regular12.drawString(
                        matrices,
                        durabilityText,
                        textX,
                        textY,
                        textColorValue.getRGB()
                );
            }
        }

        RenderSystem.disableBlend();
    }
}