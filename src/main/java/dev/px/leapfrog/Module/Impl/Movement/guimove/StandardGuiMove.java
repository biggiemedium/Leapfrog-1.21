package dev.px.leapfrog.Module.Impl.Movement.guimove;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.Impl.Movement.GuiMove;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

/**
 * Standard implementation of GuiMove with basic movement functionality
 */
public class StandardGuiMove extends Mode<GuiMove> {

    /**
     * Constructs a new Standard GuiMove mode
     *
     * @param name The name of the mode
     * @param parent The parent GuiMove module
     */
    public StandardGuiMove(String name, GuiMove parent) {
        super(name, parent);
    }

    /**
     * Handles player tick to process movement while in GUIs
     */
    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if (mc.currentScreen != null && !(mc.currentScreen instanceof ChatScreen)) {
            // Process movement keys
            KeyBinding[] keysToProcess = {
                    mc.options.forwardKey,
                    mc.options.backKey,
                    mc.options.leftKey,
                    mc.options.rightKey,
                    mc.options.jumpKey,
                    mc.options.sprintKey
            };

            for (KeyBinding key : keysToProcess) {
                key.setPressed(isKeyPressed(InputUtil.fromTranslationKey(key.getBoundKeyTranslationKey()).getCode()));
            }

            // Handle sneak if enabled
            if (getParent().isSneakEnabled()) {
                mc.options.sneakKey.setPressed(
                        isKeyPressed(InputUtil.fromTranslationKey(mc.options.sneakKey.getBoundKeyTranslationKey()).getCode())
                );
            }

            // Handle rotation with arrow keys if enabled
            if (getParent().isRotateOnArrows()) {
                processArrowKeys();
            }
        }
    }

    /**
     * Processes arrow key inputs for rotation
     */
    protected void processArrowKeys() {
        float deltaX = 0;
        float deltaY = 0;

        // Arrow keys: UP (265), DOWN (264), LEFT (263), RIGHT (262)
        if (isKeyPressed(264)) deltaY += 30f; // DOWN
        if (isKeyPressed(265)) deltaY -= 30f; // UP
        if (isKeyPressed(262)) deltaX += 30f; // RIGHT
        if (isKeyPressed(263)) deltaX -= 30f; // LEFT

        if (deltaX != 0 || deltaY != 0) {
            mc.player.changeLookDirection(deltaX, deltaY);
        }
    }

    /**
     * Checks if a key is currently pressed
     *
     * @param keyCode The key code to check
     * @return true if the key is pressed
     */
    protected boolean isKeyPressed(int keyCode) {
        return InputUtil.isKeyPressed(mc.getWindow().getHandle(), keyCode);
    }
}