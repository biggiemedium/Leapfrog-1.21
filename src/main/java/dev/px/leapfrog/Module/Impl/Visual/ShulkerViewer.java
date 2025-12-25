package dev.px.leapfrog. Module. Impl. Visual;

import com.google. common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px. leapfrog.Module.Module;
import dev.px.leapfrog.Module. api.Type;
import dev. px.leapfrog.Setting. Impl.BooleanSetting;
import dev.px.leapfrog.UI.Game. FakeShulkerScreen;
import dev.px.leapfrog. Util.Game.Block.BlockUtil;
import net.minecraft. component.DataComponentTypes;
import net.minecraft.item.ItemStack;

/**
 * @author kgriff0n
 * https://github.com/kgriff0n/shulker-preview/tree/master
 */
@Module. ModuleInterface(name = "Shulker Viewer", type = Type.Visual, description = "Displays contents of shulker box when held")
public class ShulkerViewer extends Module {

    private static boolean registered = false;

    private BooleanSetting requireSneak = new BooleanSetting("Require Sneak", this, false);
    private BooleanSetting mainHandOnly = new BooleanSetting("Main Hand Only", this, false);

    public ShulkerViewer() {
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

        ItemStack mainHand = mc.player.getMainHandStack();
        if (isShulkerBox(mainHand)) {
            return mainHand;
        }

        ItemStack offHand = mc.player.getOffHandStack();
        if (isShulkerBox(offHand)) {
            return offHand;
        }

        return null;
    }

    private boolean isShulkerBox(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return BlockUtil.SHULKER_COLORS.containsKey(stack.getItem());
    }

    private boolean hasContents(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.contains(DataComponentTypes.CONTAINER);
    }
}