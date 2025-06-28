package dev.px.leapfrog.Event.Player.Movement;

import dev.px.leapfrog.Event.Event;
import net.minecraft.util.math.Vec3d;

public class PlayerStrafeEvent extends Event {

        private Vec3d movementInput;
        private float speed;
        private float yaw;
        private Vec3d velocity;

    public PlayerStrafeEvent(Vec3d movementInput, float speed, float yaw, Vec3d velocity){
            this.movementInput = movementInput;
            this.speed = speed;
            this.yaw = yaw;
            this.velocity = velocity;
        }

        public Vec3d getMovementInput () {
            return this.movementInput;
        }

        public float getSpeed () {
            return this.speed;
        }

        public Vec3d getVelocity () {
            return this.velocity;
        }

        public void setVelocity (net.minecraft.util.math.Vec3d velocity){
            this.velocity = velocity;
        }

        public float getYaw () {
            return yaw;
        }

        public void setMovementInput (net.minecraft.util.math.Vec3d movementInput){
            this.movementInput = movementInput;
        }

        public void setSpeed ( float speed){
            this.speed = speed;
        }

        public void setYaw ( float yaw){
            this.yaw = yaw;
        }
}
