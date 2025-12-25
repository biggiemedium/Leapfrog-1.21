package dev.px.leapfrog. Module. Impl. Visual;

import com.google.common.eventbus.Subscribe;
import dev. px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog. Event. Render.Screen.RenderScreenEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting. Impl.BooleanSetting;
import dev.px.leapfrog.UI.Game.FakeShulkerScreen;
import dev.px. leapfrog. Util.Game.Block.BlockUtil;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net. minecraft.client.gui.screen. ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;

/**
 * @author kgriff0n
 * https://github.com/kgriff0n/shulker-preview/tree/master
 *
 * @see FakeShulkerScreen
 * @see dev.px.leapfrog.mixin.GUI.MixinHandledScreen
 */
@Module. ModuleInterface(name = "Shulker Viewer", type = Type.Visual, description = "Displays contents of shulker box when held")
public class ShulkerViewer extends Module {

    private static boolean registered = false;
    public static ShulkerViewer INSTANCE;

    public BooleanSetting inGame = new BooleanSetting("In Game", this, true);
    private BooleanSetting requireSneak = new BooleanSetting("Require Sneak", this, false,
            () -> !inGame.getValue());
    private BooleanSetting mainHandOnly = new BooleanSetting("Main Hand Only", this, false,
            () -> !inGame.getValue());

    public BooleanSetting inventory = new BooleanSetting("Inventory", this, true);

    public ShulkerViewer() {
        INSTANCE = this;
        // Register the HUD callback only once
        if (!registered) {
            FakeShulkerScreen.register();
            registered = true;
        }
    }

    @Override
    protected void onDisable() {
        FakeShulkerScreen.clear();
    }

    @Subscribe
    public void onPlayerTick(PlayerTickEvent event) {
        if (isNullCheck()) return;

        // Only handle in-game preview if "In Game" setting is enabled
        if (!inGame.getValue()) {
            FakeShulkerScreen.clear();
            return;
        }

        // Don't handle held item preview if we're in an inventory screen and inventory mode is enabled
        if (inventory. getValue() && mc.currentScreen instanceof HandledScreen) {
            FakeShulkerScreen.clear();
            return;
        }

        ItemStack heldItem = getHeldShulker();
        boolean holding = heldItem != null && isShulkerBox(heldItem);

        if (holding) {
            if (requireSneak.getValue() && !mc.player.isSneaking()) {
                FakeShulkerScreen.clear();
                return;
            }

            if (hasContents(heldItem)) {
                FakeShulkerScreen.setShulker(heldItem);
            }
        } else {
            FakeShulkerScreen.clear();
        }
    }

    private ItemStack getHeldShulker() {
        if (mainHandOnly.getValue()) {
            return mc.player.getMainHandStack();
        }

        ItemStack mainHand = mc.player. getMainHandStack();
        if (isShulkerBox(mainHand)) {
            return mainHand;
        }

        ItemStack offHand = mc. player.getOffHandStack();
        if (isShulkerBox(offHand)) {
            return offHand;
        }

        return null;
    }

    public boolean isShulkerBox(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return BlockUtil.SHULKER_COLORS.containsKey(stack. getItem());
    }

    private boolean hasContents(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.contains(DataComponentTypes.CONTAINER);
    }
}