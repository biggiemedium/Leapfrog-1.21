package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Entity.Camera.EntityCameraPositionEvent;
import dev.px.leapfrog.Event.Entity.Camera.EntityCameraRotationEvent;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Game.KeyPressEvent;
import dev.px.leapfrog.Event.Input.InputMouseUpdateEvent;
import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Render.Camera.RenderCameraPerspectiveEvent;
import dev.px.leapfrog.Event.Render.Camera.RenderCameraPositionEvent;
import dev.px.leapfrog.Event.Render.Camera.RenderCameraRotationEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Math.Rotations.Rotation;
import dev.px.leapfrog.Util.Math.Rotations.RotationUtil;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

/**
 * @author Shoreline Client
 */
@Module.ModuleInterface(name = "Free Cam", type = Type.Visual, description = "Allows 3rd person flying around")
public class FreeCam extends Module {

    public FreeCam() {

    }

    private NumberSetting moveSpeed = new NumberSetting("Speed", this, 4f, 0.1f, 10f, 1);
    private ModeSetting freeCamMode = new ModeSetting("Mode", this)
            .add(new SubMode("Player"), new SubMode("Camera"))
            .setDefault("Camera");

    private BooleanSetting renderSelf = new BooleanSetting("Render self", this, true);

    public Vec3d position, lastPosition;
    private boolean control = false;
    private float yaw, pitch;

    @Override
    protected void onEnable() {
        if(isNullCheck()) return;

        control = false;

        position = mc.gameRenderer.getCamera().getPos();
        lastPosition = position;

        yaw = mc.player.getYaw();
        pitch = mc.player.getPitch();

        mc.player.input = new FreecamKeyboardInput(mc.options);

    }

    @Override
    protected void onDisable() {
        if (isNullCheck()) return;
        mc.player.input = new KeyboardInput(mc.options);

    }

    @Subscribe
    public void onKeyPress(KeyPressEvent event) {

    }

    @Subscribe
    public void onCameraRotate(RenderCameraRotationEvent event) {
        event.cancel();
        event.setPitch(pitch);
        event.setYaw(yaw);
    }

    @Subscribe
    public void onMouse(InputMouseUpdateEvent event) {
        if (!control) {
            event.cancel();
            changeLookDirection(event.getDeltaX(), event.getDeltaY());
        }
    }

    @Subscribe
    public void onCameraPosition(RenderCameraPositionEvent event) {
        event.setPosition(control ? position : lastPosition.lerp(position, event.getLastTickDelta()));
    }

    @Subscribe
    public void onEntityCameraPosition(EntityCameraPositionEvent event) {
        if (event.getEntity() != mc.player) return;
        if (!control && freeCamMode.getValue().getName().equalsIgnoreCase("Camera")) {
            event.setPosition(position);
        }
    }

    @Subscribe
    public void onEntityCameraRotation(EntityCameraRotationEvent event) {
        if (event.getEntity() != mc.player) return;
        if (!control && freeCamMode.getValue().getName().equalsIgnoreCase("Camera")) {
            event.setPosition(RotationUtil.getRotationVector(pitch, yaw));
        }
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if (event.getStage() != Event.Stage.Pre) return;

    }

    @Subscribe
    public void onPerspective(RenderCameraPerspectiveEvent event) {
        event.cancel();
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        this.toggle();
    }

    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        this.toggle();
    }

    public class FreecamKeyboardInput extends KeyboardInput {

        private final GameOptions options;

        public FreecamKeyboardInput(GameOptions options) {
            super(options);
            this.options = options;
        }

        @Override
        public void tick(boolean slowDown, float slowDownFactor) {
            if (control) {
                super.tick(slowDown, slowDownFactor);
            } else {
                unset();
                float speed = moveSpeed.getValue().floatValue() / 10f;
                float fakeMovementForward = getMovementMultiplier(options.forwardKey.isPressed(), options.backKey.isPressed());
                float fakeMovementSideways = getMovementMultiplier(options.leftKey.isPressed(), options.rightKey.isPressed());
                Vec2f dir = handleVanillaMotion(speed, fakeMovementForward, fakeMovementSideways);

                float y = 0;
                if (options.jumpKey.isPressed()) {
                    y += speed;
                } else if (options.sneakKey.isPressed()) {
                    y -= speed;
                }

                lastPosition = position;
                position = position.add(dir.x, y, dir.y);
            }
        }

        private void unset() {
            this.pressingForward = false;
            this.pressingBack = false;
            this.pressingLeft = false;
            this.pressingRight = false;
            this.movementForward = 0;
            this.movementSideways = 0;
            this.jumping = false;
            this.sneaking = false;
        }
    }

    /**
     * @see KeyboardInput#getMovementMultiplier(boolean, boolean)
     */
    private float getMovementMultiplier(boolean positive, boolean negative) {
        if (positive == negative) {
            return 0.0F;
        } else {
            return positive ? 1.0F : -1.0F;
        }
    }

    /**
     * Modified version of {@link net.shoreline.client.impl.module.movement.SpeedModule#handleVanillaMotion(float)}
     */
    private Vec2f handleVanillaMotion(final float speed, float forward, float strafe) {
        if (forward == 0.0f && strafe == 0.0f) {
            return Vec2f.ZERO;
        } else if (forward != 0.0f && strafe != 0.0f) {
            forward *= (float) Math.sin(0.7853981633974483);
            strafe *= (float) Math.cos(0.7853981633974483);
        }
        return new Vec2f((float) (forward * speed * -Math.sin(Math.toRadians(yaw)) + strafe * speed * Math.cos(Math.toRadians(yaw))),
                (float) (forward * speed * Math.cos(Math.toRadians(yaw)) - strafe * speed * -Math.sin(Math.toRadians(yaw))));
    }

    /**
     *
     * @param cursorDeltaX
     * @param cursorDeltaY
     * @see net.minecraft.entity.Entity#changeLookDirection(double, double)
     */
    private void changeLookDirection(double cursorDeltaX, double cursorDeltaY) {
        float f = (float)cursorDeltaY * 0.15F;
        float g = (float)cursorDeltaX * 0.15F;
        this.pitch += f;
        this.yaw += g;
        this.pitch = MathHelper.clamp(pitch, -90.0F, 90.0F);
    }

    public enum Interact {
        PLAYER,
        CAMERA
    }
}
