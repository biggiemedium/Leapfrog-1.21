package dev.px.leapfrog.UI. Game;

import dev.px.leapfrog. Util.Game. Block. BlockUtil;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft. client.render.RenderTickCounter;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft. item.Items;
import net. minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.awt.*;
import java. util.List;

public class FakeShulkerScreen {

    private static final Identifier TEXTURE =
            Identifier.of("leapfrog", "textures/fake_shulker_box.png");

    private static ItemStack shulker;

    public static void setShulker(ItemStack stack) {
        shulker = stack;
    }

    public static void clear() {
        shulker = null;
    }

    public static void register() {
        HudRenderCallback.EVENT.register(FakeShulkerScreen::render);
    }

    private static void render(DrawContext context, RenderTickCounter renderTickCounter) {
        if (shulker == null || shulker.isEmpty()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if (! shulker.contains(DataComponentTypes.CONTAINER)) return;

        List<ItemStack> inventory = shulker
                .get(DataComponentTypes. CONTAINER)
                .stream()
                .toList();

        int bgWidth = 176;
        int bgHeight = 78;

        int x = (context.getScaledWindowWidth() - bgWidth) / 2;
        int y = (context.getScaledWindowHeight() - bgHeight) / 2;

        // Get shulker color
        Color color = BlockUtil. SHULKER_COLORS.get(shulker.getItem());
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
                shulker.getName(),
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
            context. drawItem(item, x, y);
            context.drawItemInSlot(mc.textRenderer, item, x, y);

            x += 18;

            if (count % 9 == 0) {
                x = baseX;
                y += 18;
            }
        }
    }
}