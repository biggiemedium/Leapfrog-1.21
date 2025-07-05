package dev.px.leapfrog.Manager.Client;

import dev.px.leapfrog.Leapfrog;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Manages all custom sound‑events for LeapFrog.
 * Access it with {@code Leapfrog.SOUND}
 *
 * When adding a sound add to the sounds.json
 * Located at -> assets/leapfrog/sounds.json
 */
public class SoundManager extends ArrayList<SoundEvent> {

    public final Identifier ZELDA_GAME_OVER_SOUND = Identifier.of("leapfrog", "zeldagameover"); // rainbowgameover
    public SoundEvent ZELDA_GAME_OVER_SOUND_EVENT = SoundEvent.of(ZELDA_GAME_OVER_SOUND);

    public final Identifier RAINBOW_SIX_GAME_OVER_SOUND = Identifier.of("leapfrog", "rainbowgameover");
    public SoundEvent RAINBOW_SIX_GAME_OVER_SOUND_EVENT = SoundEvent.of(RAINBOW_SIX_GAME_OVER_SOUND);

    public final Identifier CONTAINER_FAIL_1_SOUND       = Identifier.of("leapfrog", "containerfail1");
    public final Identifier CONTAINER_FAIL_2_SOUND       = Identifier.of("leapfrog", "containerfail2");
    public final Identifier CONTAINER_FAIL_3_SOUND       = Identifier.of("leapfrog", "containerfail3");
    public final Identifier CONTAINER_FAIL_4_SOUND       = Identifier.of("leapfrog", "containerfail4");
    public final Identifier DEFUSE_FAIL_SOUND            = Identifier.of("leapfrog", "defusefail");

    public SoundEvent CONTAINER_FAIL_1_SOUND_EVENT;
    public SoundEvent CONTAINER_FAIL_2_SOUND_EVENT;
    public SoundEvent CONTAINER_FAIL_3_SOUND_EVENT;
    public SoundEvent CONTAINER_FAIL_4_SOUND_EVENT;
    public SoundEvent DEFUSE_FAIL_SOUND_EVENT;

    public SoundManager() {
        ZELDA_GAME_OVER_SOUND_EVENT = register("zeldagameover");
        RAINBOW_SIX_GAME_OVER_SOUND_EVENT = register("rainbowgameover");

        CONTAINER_FAIL_1_SOUND_EVENT      = register("containerfail1");
        CONTAINER_FAIL_2_SOUND_EVENT      = register("containerfail2");
        CONTAINER_FAIL_3_SOUND_EVENT      = register("containerfail3");
        CONTAINER_FAIL_4_SOUND_EVENT      = register("containerfail4");

        DEFUSE_FAIL_SOUND_EVENT           = register("defusefail");

        // Alphabetical list (optional, but tidy)
        this.sort((s1, s2) ->
                Registries.SOUND_EVENT.getId(s1).getPath()
                        .compareTo(Registries.SOUND_EVENT.getId(s2).getPath()));
    }

    /**
     * Registers a sound‑event.
     *
     * @param name asset path without the "sounds/" prefix or ".ogg" extension
     *             (e.g. {@code "zelda_game_over"}).
     * @return the created {@link SoundEvent}
     */
    public SoundEvent register(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Sound name cannot be null or blank.");
        }

        Identifier id = Identifier.of("leapfrog", name);

        if (this.stream().anyMatch(e -> Registries.SOUND_EVENT.getId(e).equals(id))) {
            throw new IllegalArgumentException("Sound already registered: " + id);
        }

        SoundEvent event = SoundEvent.of(id);
        Registry.register(Registries.SOUND_EVENT, id, event);
        this.add(event);

        Leapfrog.LOGGER.info("Registered sound: {}", id);
        return event;
    }

    /**
     * Gets a sound by its asset‑path (case‑insensitive).
     */
    public SoundEvent getSound(Supplier<String> name) {
        return this.stream()
                .filter(event -> Registries.SOUND_EVENT
                        .getId(event)
                        .getPath()
                        .equalsIgnoreCase(name.get()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets a sound by its full identifier.
     */
    public SoundEvent getSound(Identifier id) {
        return this.stream()
                .filter(event -> Registries.SOUND_EVENT.getId(event).equals(id))
                .findFirst()
                .orElse(null);
    }

    /**
     * Unmodifiable snapshot of all registered sounds.
     */
    public Collection<SoundEvent> getAll() {
        return this.stream().collect(Collectors.toUnmodifiableList());
    }
}
