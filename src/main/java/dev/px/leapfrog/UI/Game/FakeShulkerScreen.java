package dev.px.leapfrog.UI.Game;

import dev.px.leapfrog. Util.Game.Block. BlockUtil;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net. minecraft.client.gui.DrawContext;
import net.minecraft. client.render.RenderTickCounter;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.awt.*;
import java.util.List;

public class FakeShulkerScreen {

    private static final Identifier TEXTURE =
            Identifier.of("leapfrog", "textures/fake_shulker_box.png");

    private static ItemStack shulker;
    private static boolean inventoryMode = false;
    private static int cursorX = 0;
    private static int cursorY = 0;

    public static void setShulker(ItemStack stack) {
        shulker = stack;
        inventoryMode = false;
    }

    public static void setShulkerAtCursor(ItemStack stack, int mouseX, int mouseY) {
        shulker = stack;
        inventoryMode = true;
        cursorX = mouseX;
        cursorY = mouseY;
    }

    public static void clear() {
        shulker = null;
        inventoryMode = false;
    }

    public static void clearInventoryMode() {
        if (inventoryMode) {
            shulker = null;
            inventoryMode = false;
        }
    }

    public static void register() {
        HudRenderCallback.EVENT.register(FakeShulkerScreen:: render);
    }

    /**
     * HUD rendering - only for when held in hand (not in inventory mode)
     */
    private static void render(DrawContext context, RenderTickCounter renderTickCounter) {
        if (inventoryMode) return; // Don't render via HUD when in inventory mode
        if (shulker == null || shulker.isEmpty()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if (! shulker.contains(DataComponentTypes.CONTAINER)) return;

        List<ItemStack> inventory = shulker
                .get(DataComponentTypes.CONTAINER)
                .stream()
                .toList();

        int bgWidth = 176;
        int bgHeight = 78;

        // Centered on screen
        int x = (context.getScaledWindowWidth() - bgWidth) / 2;
        int y = (context.getScaledWindowHeight() - bgHeight) / 2;

        renderShulkerBox(context, shulker, inventory, x, y, bgWidth, bgHeight);
    }

    /**
     * Manual rendering for inventory mode - called from mixin at high Z-level
     */
    public static void renderInventoryPreview(DrawContext context, int mouseX, int mouseY) {
        if (!inventoryMode || shulker == null || shulker.isEmpty()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if (!shulker.contains(DataComponentTypes. CONTAINER)) return;

        List<ItemStack> inventory = shulker
                .get(DataComponentTypes.CONTAINER)
                .stream()
                .toList();

        int bgWidth = 176;
        int bgHeight = 78;

        // Position at top-right of cursor with offset
        int x = cursorX + 15;
        int y = cursorY - 10;

        // Keep it on screen
        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        if (x + bgWidth > screenWidth) {
            x = cursorX - bgWidth - 5; // Show on left of cursor instead
        }
        if (y + bgHeight > screenHeight) {
            y = screenHeight - bgHeight;
        }
        if (y < 0) {
            y = 0;
        }

        // Push matrix to render on top
        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 400); // High Z value to render on top

        renderShulkerBox(context, shulker, inventory, x, y, bgWidth, bgHeight);

        context.getMatrices().pop();
    }

    /**
     * Shared rendering logic
     */
    private static void renderShulkerBox(DrawContext context, ItemStack shulkerStack, List<ItemStack> inventory, int x, int y, int bgWidth, int bgHeight) {
        MinecraftClient mc = MinecraftClient.getInstance();

        // Get shulker color
        Color color = BlockUtil. SHULKER_COLORS.get(shulkerStack. getItem());
        int colorRGB = color != null ? color.getRGB() : 0xFFFFFFFF;

        // Background with color tint
        context.drawTexture(
                TEXTURE,
                x,
                y,
                0,
                0,
                bgWidth, bgHeight,
                256,
                256
        );

        // Title
        context.drawText(
                mc.textRenderer,
                shulkerStack.getName(),
                x + 8,
                y + 6,
                0xFF404040,
                false
        );

        // Items
        renderItems(context, inventory, x + 8, y + 18, mc);
    }

    private static void renderItems(
            DrawContext context,
            List<ItemStack> inventory,
            int x, int y,
            MinecraftClient mc
    ) {
        int baseX = x;
        int count = 0;

        for (ItemStack item : inventory) {
            count++;

            // Render item and its overlay (stack count, durability, etc.)
            context.drawItem(item, x, y);
            context.drawItemInSlot(mc. textRenderer, item, x, y);

            x += 18;

            if (count % 9 == 0) {
                x = baseX;
                y += 18;
            }
        }
    }
}