package dev.px.leapfrog.Module.Impl.Movement.speed;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerStrafeEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerTravelEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.Speed;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;

public class NCPSpeed extends Mode<Speed> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public NCPSpeed(String name, Speed parent) {
        super(name, parent);
    }

    private final NumberSetting jumpMotion = new NumberSetting("Jump Motion", this, 0.4, 0.4, 0.42F, 2);
    private final NumberSetting groundSpeed = new NumberSetting("Ground Speed", this, 1.75, 0.1, 2.5, 2);
    private final NumberSetting bunnySlope = new NumberSetting("Bunny Slope", this, 0.66, 0, 1, 1);
    private final NumberSetting timer = new NumberSetting("Timer", this, 1, 0.1, 10, 1);

    private boolean reset;
    private double speed;

    @Subscribe
    public void onTravel(PlayerStrafeEvent event) {
       // event.cancel();
        final double base = MovementUtil.getAllowedHorizontalDistance();

        if (MovementUtil.isMoving()) {
            switch (Leapfrog.POSITION.getOffGroundTicks()) {
                case 0:
                    float jumpMotion = this.jumpMotion.getValue().floatValue();

                    float motion = mc.player.horizontalCollision ? 0.42F : jumpMotion == 0.4f ? jumpMotion : 0.42f;
                    MovementUtil.setMotionY(MovementUtil.jumpBoostMotion(motion));
                    speed = base * groundSpeed.getValue().doubleValue();
                    break;

                case 1:
                    speed -= (bunnySlope.getValue().doubleValue() * (speed - base));
                    break;

                default:
                    speed -= speed / MovementUtil.BUNNY_FRICTION;
                    break;
            }

       //     mc.timer.timerSpeed = timer.getValue().floatValue();
            Leapfrog.TICK.adjustTick().rate(timer.getValue().floatValue()).highPriority();

            reset = false;
        } else if (!reset) {
            speed = MovementUtil.getAllowedHorizontalDistance();
         //   mc.timer.timerSpeed = 1;
            Leapfrog.TICK.adjustTick().rate(1.0F).highPriority();
            reset = true;
        }

        if (mc.player.horizontalCollision) {
            speed = MovementUtil.getAllowedHorizontalDistance();
        }


      //  event.setVelocity(Math.max(speed, base), Math.random() / 2000);
     //   MovementUtil.setMotionXZ(Math.max(speed, base), Math.random() / 2000);
        event.setSpeed((float) Math.max(speed, base) * (Math.random() / 200));
    }

    @Override
    public void onDisable() {
        this.speed = 0;
        Leapfrog.TICK.adjustTick().rate(1.0F).highPriority();
    }
}
