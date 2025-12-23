package dev.px.leapfrog.Event.Sound;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.sound.SoundInstance;

public class SoundEvent extends Event {

    private final SoundInstance sound;

    public SoundEvent(SoundInstance sound) {
        this.sound = sound;
    }

    public SoundInstance getSound() {
        return sound;
    }
}
