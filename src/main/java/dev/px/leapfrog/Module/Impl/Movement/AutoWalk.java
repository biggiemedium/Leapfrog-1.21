package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Game.KeyPressEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMoveEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Visual.FreeCam;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Render.ChatUtil;
import net.minecraft.util.math.ChunkPos;

@Module.ModuleInterface(name = "Auto Walk", type = Type.Movement, description = "Automatically walks for you")
public class AutoWalk extends Module {

    private ModeSetting direction = new ModeSetting("Direction", this)
            .add(new SubMode("Forward"), new SubMode("Backward"), new SubMode("Left"), new SubMode("Right"))
            .setDefault("Forward");

    private BooleanSetting disableOnInput = new BooleanSetting("Disable on Input", this, false);
    private BooleanSetting disableOnFreeCamInput = new BooleanSetting("Freecam Input", this, false,
            () -> !disableOnInput.getValue());
    private BooleanSetting waitForChunk = new BooleanSetting("Wait For Chunk", this, false);
    private BooleanSetting disableOnY = new BooleanSetting("Disable on Y Change", this, false);
    private BooleanSetting sprint = new BooleanSetting("Sprint", this, false);
    private BooleanSetting jump = new BooleanSetting("Jump", this, false);

    private ChunkPos lastChunkPos = null;
    private double lastY = 0.0;

    @Subscribe
    public void onKeyPress(KeyPressEvent event) { // Toggle on input
        if (!disableOnInput.getValue()) return;
        if(Leapfrog.MODULE.isModuleToggled(FreeCam.class) && !disableOnFreeCamInput.getValue()) return;

        if (isMovementKey(event.getKey())) {
            this.toggle();
            ChatUtil.info("Movement key detected! Toggling AutoWalk...");
        }
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if (isNullCheck()) return;

        // Check for Y movement -> ignore if jump setting is enabled
        if (disableOnY.getValue() && !jump.getValue() && Math.abs(mc.player.getY() - lastY) > 0.1) {
            this.toggle();
            ChatUtil.info("Y movement detected! Toggling AutoWalk...");
            return;
        }
        lastY = mc.player.getY();

        if (waitForChunk.getValue()) {
            ChunkPos currentChunk = new ChunkPos(mc.player.getBlockPos());
            if (lastChunkPos != null && !currentChunk.equals(lastChunkPos)) {
                // Player moved to a new chunk -> check if it's loaded
                if (mc.world.getChunkManager().isChunkLoaded(currentChunk.x, currentChunk.z)) {
                    lastChunkPos = currentChunk;
                } else {
                    // Chunk not loaded -> wait...
                    return;
                }
            } else if (lastChunkPos == null) {
                lastChunkPos = currentChunk;
            }
        }
        applyMovement();
    }

    @Subscribe
    public void onPlayerMove(PlayerMoveEvent event) {
        if (isNullCheck()) return;

        if (waitForChunk.getValue()) {
            int chunkX = (int) ((mc.player.getX() + event.getMovement().x * 2) / 16);
            int chunkZ = (int) ((mc.player.getZ() + event.getMovement().z * 2) / 16);

            if (!mc.world.getChunkManager().isChunkLoaded(chunkX, chunkZ)) {
                // Stop horizontal movement if chunk isn't loaded
                event.setMovement(event.getMovement().multiply(0, 1, 0));
            }
        }
    }

    private void applyMovement() {
        if (mc.player == null || mc.world == null) return;
        unpressMovementKeys();

        switch (direction.getValue().getName()) {
            case "Forward" -> mc.options.forwardKey.setPressed(true);
            case "Backward" -> mc.options.backKey.setPressed(true);
            case "Left" -> mc.options.leftKey.setPressed(true);
            case "Right" -> mc.options.rightKey.setPressed(true);
        }

        if (sprint.getValue()) {
            mc.options.sprintKey.setPressed(true);
        }

        if (jump.getValue() && mc.player.isOnGround()) {
            mc.options.jumpKey.setPressed(true);
        }
    }

    private void unpressMovementKeys() {
        mc.options.forwardKey.setPressed(false);
        mc.options.backKey.setPressed(false);
        mc.options.leftKey.setPressed(false);
        mc.options.rightKey.setPressed(false);
    }

    private boolean isMovementKey(int key) {
        return mc.options.forwardKey.matchesKey(key, 0)
                || mc.options.backKey.matchesKey(key, 0)
                || mc.options.leftKey.matchesKey(key, 0)
                || mc.options.rightKey.matchesKey(key, 0)
                || mc.options.sneakKey.matchesKey(key, 0)
                || mc.options.jumpKey.matchesKey(key, 0);
    }

    @Override
    public void onDisable() {
        super.onDisable();

        // Cleanup on disable
        if (mc.options != null) {
            unpressMovementKeys();
            mc.options.sprintKey.setPressed(false);
            mc.options.jumpKey.setPressed(false);
        }

        lastChunkPos = null;
        lastY = 0.0;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (mc.player != null) {
            lastChunkPos = new ChunkPos(mc.player.getBlockPos());
            lastY = mc.player.getY();
        }
    }
}