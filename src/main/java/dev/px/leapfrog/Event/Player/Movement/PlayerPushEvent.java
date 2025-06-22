package dev.px.leapfrog.Event.Player.Movement;

import dev.px.leapfrog.Event.Event;

/**
 * Fired when the player is pushed out of blocks by the game engine.
 *
 * This is mainly used to prevent unwanted position correction or rubberbanding
 * when standing too close to a block's collision.
 *
 * Posted from {@link dev.px.leapfrog.mixin.Entity.MixinClientPlayerEntity#onPushOutOfBlocks}.
 *
 * Cancelling this event will stop Minecraft's default push-out-of-blocks behavior.
 *
 * @see net.minecraft.entity.Entity#pushOutOfBlocks(double, double)
 */
public class PlayerPushEvent extends Event {
}
