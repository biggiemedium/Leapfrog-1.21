package dev.px.leapfrog.Manager.Game;

import dev.px.leapfrog.Event.Client.AddSocialProfileEvent;
import dev.px.leapfrog.Event.Client.RemoveSocialProfileEvent;
import dev.px.leapfrog.Event.Client.UpdateSocialProfileEvent;
import dev.px. leapfrog.Leapfrog;
import dev. px.leapfrog. Util.ADT.EntityTracker.Social. Relationship;
import dev.px. leapfrog.Util. ADT.EntityTracker.Social.SocialProfile;
import dev.px.leapfrog. Util.Global;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream. Collectors;

/**
 * Manager responsible for tracking player social relationships
 * Provides efficient lookup methods for profiles by name, relationship, or criteria
 */
public class SocialManager extends ArrayList<SocialProfile> implements Global {

    public SocialManager() {
        super();
    }

    /**
     * Registers a social profile to the manager
     * @param profile The profile to register
     */
    public void register(SocialProfile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("SocialProfile cannot be null.");
        }

        if (this.stream().anyMatch(p -> p.getName().equalsIgnoreCase(profile.getName()))) {
            throw new IllegalArgumentException("Profile already registered:  " + profile.getName());
        }

        this.add(profile);

        // Post event
        Leapfrog.EVENT_BUS.post(new AddSocialProfileEvent(profile));
    }

    /**
     * Add or update a player's social profile
     * @param name The player's name
     * @param relation The relationship status
     */
    public void setRelation(String name, Relationship relation) {
        Optional<SocialProfile> existing = getProfile(name);
        if (existing.isPresent()) {
            SocialProfile profile = existing.get();
            Relationship oldRelation = profile.getRelation();

            // Only update and post event if the relationship actually changed
            if (oldRelation != relation) {
                profile.setRelation(relation);
                Leapfrog.EVENT_BUS.post(new UpdateSocialProfileEvent(profile, oldRelation, relation));
            }
        } else {
            SocialProfile newProfile = new SocialProfile(name, relation);
            this.add(newProfile);
            Leapfrog.EVENT_BUS.post(new AddSocialProfileEvent(newProfile));
        }
    }

    /**
     * Add or update a player's social profile using supplier
     * @param name Supplier of the player's name
     * @param relation Supplier of the relationship status
     */
    public void setRelation(Supplier<String> name, Supplier<Relationship> relation) {
        setRelation(name.get(), relation.get());
    }

    /**
     * Add a friend (convenience method)
     * @param name The player's name
     */
    public void addFriend(String name) {
        setRelation(name, Relationship. FRIEND);
    }

    /**
     * Remove a player from the social list entirely
     * @param name The player's name
     */
    public void removeProfile(String name) {
        Optional<SocialProfile> profile = getProfile(name);

        if (profile.isPresent()) {
            SocialProfile removed = profile.get();
            this.removeIf(p -> p.getName().equalsIgnoreCase(name));

            // Post event with the removed profile's data
            Leapfrog. EVENT_BUS.post(new RemoveSocialProfileEvent(removed));
        }
    }

    /**
     * Remove a player from the social list using supplier
     * @param name Supplier of the player's name
     */
    public void removeProfile(Supplier<String> name) {
        removeProfile(name.get());
    }

    /**
     * Legacy method - removes friend
     * @param name The player's name
     */
    public void removeFriend(String name) {
        removeProfile(name);
    }

    /**
     * Gets a player's social profile by name
     * @param name The player's name
     * @return Optional containing the profile if found
     */
    public Optional<SocialProfile> getProfile(String name) {
        return this.stream()
                .filter(p -> p.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    /**
     * Gets a player's social profile by name supplier
     * use by LeapFrog.SOCIAL.getProfile(() -> "PlayerName")
     *
     * @param name Supplier of the player's name
     * @return Optional containing the profile if found
     */
    public Optional<SocialProfile> getProfile(Supplier<String> name) {
        return this.stream()
                .filter(p -> p.getName().equalsIgnoreCase(name.get()))
                .findFirst();
    }

    /**
     * Gets a player's relationship status
     * @param name The player's name
     * @return The relationship status, or NEUTRAL if not tracked
     */
    public Relationship getRelation(String name) {
        return getProfile(name)
                .map(SocialProfile::getRelation)
                .orElse(Relationship. NEUTRAL);
    }

    /**
     * Gets a player's relationship status using supplier
     * @param name Supplier of the player's name
     * @return The relationship status, or NEUTRAL if not tracked
     */
    public Relationship getRelation(Supplier<String> name) {
        return getRelation(name.get());
    }

    /**
     * Gets all profiles with a specific relationship
     * @param relation The relationship type to filter by
     * @return A list of profiles matching the specified relationship
     */
    public ArrayList<SocialProfile> getProfilesByRelation(Relationship relation) {
        return this.stream()
                .filter(p -> p. getRelation() == relation)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets all profiles with a specific relationship from a supplier
     * @param relation Supplier of the relationship type to filter by
     * @return A list of profiles matching the specified relationship
     */
    public ArrayList<SocialProfile> getProfilesByRelation(Supplier<Relationship> relation) {
        return this.stream()
                .filter(p -> p.getRelation() == relation.get())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Check if player is a friend
     * @param name The player's name
     * @return True if the player is a friend
     */
    public boolean isFriend(String name) {
        return hasRelation(name, Relationship. FRIEND);
    }

    /**
     * Check if player is a friend using supplier
     * @param name Supplier of the player's name
     * @return True if the player is a friend
     */
    public boolean isFriend(Supplier<String> name) {
        return isFriend(name. get());
    }

    /**
     * Check if player has a specific relationship
     * @param name The player's name
     * @param relation The relationship to check for
     * @return True if the player has the specified relationship
     */
    public boolean hasRelation(String name, Relationship relation) {
        return getProfile(name)
                .map(p -> p.getRelation() == relation)
                .orElse(false);
    }

    /**
     * Check if player has a specific relationship using suppliers
     * @param name Supplier of the player's name
     * @param relation Supplier of the relationship to check for
     * @return True if the player has the specified relationship
     */
    public boolean hasRelation(Supplier<String> name, Supplier<Relationship> relation) {
        return hasRelation(name.get(), relation.get());
    }

    /**
     * Check if player is hostile
     * @param name The player's name
     * @return True if the player is hostile
     */
    public boolean isHostile(String name) {
        return hasRelation(name, Relationship. HOSTILE);
    }

    /**
     * Check if player is hostile using supplier
     * @param name Supplier of the player's name
     * @return True if the player is hostile
     */
    public boolean isHostile(Supplier<String> name) {
        return isHostile(name.get());
    }

    /**
     * Check if player should be avoided
     * @param name The player's name
     * @return True if the player should be avoided
     */
    public boolean shouldAvoid(String name) {
        return hasRelation(name, Relationship.AVOID);
    }

    /**
     * Check if player should be avoided using supplier
     * @param name Supplier of the player's name
     * @return True if the player should be avoided
     */
    public boolean shouldAvoid(Supplier<String> name) {
        return shouldAvoid(name.get());
    }

    /**
     * Check if player is cool/positive
     * @param name The player's name
     * @return True if the player is cool
     */
    public boolean isCool(String name) {
        return hasRelation(name, Relationship.COOL);
    }

    /**
     * Check if player is cool/positive using supplier
     * @param name Supplier of the player's name
     * @return True if the player is cool
     */
    public boolean isCool(Supplier<String> name) {
        return isCool(name.get());
    }

    /**
     * Check if player is neutral (either explicitly or not tracked)
     * @param name The player's name
     * @return True if the player is neutral
     */
    public boolean isNeutral(String name) {
        return getRelation(name) == Relationship.NEUTRAL;
    }

    /**
     * Check if player is neutral using supplier
     * @param name Supplier of the player's name
     * @return True if the player is neutral
     */
    public boolean isNeutral(Supplier<String> name) {
        return isNeutral(name.get());
    }

    /**
     * Get all friends
     * @return A list of all friend profiles
     */
    public ArrayList<SocialProfile> getFriends() {
        return getProfilesByRelation(Relationship.FRIEND);
    }

    /**
     * Get all hostile players
     * @return A list of all hostile profiles
     */
    public ArrayList<SocialProfile> getHostiles() {
        return getProfilesByRelation(Relationship. HOSTILE);
    }

    /**
     * Get all cool players
     * @return A list of all cool profiles
     */
    public ArrayList<SocialProfile> getCoolPlayers() {
        return getProfilesByRelation(Relationship. COOL);
    }

    /**
     * Get all players to avoid
     * @return A list of all avoid profiles
     */
    public ArrayList<SocialProfile> getAvoidPlayers() {
        return getProfilesByRelation(Relationship. AVOID);
    }

    /**
     * Check if player is tracked (has any relationship assigned)
     * @param name The player's name
     * @return True if the player is tracked
     */
    public boolean isTracked(String name) {
        return getProfile(name).isPresent();
    }

    /**
     * Check if player is tracked using supplier
     * @param name Supplier of the player's name
     * @return True if the player is tracked
     */
    public boolean isTracked(Supplier<String> name) {
        return isTracked(name. get());
    }

    /**
     * Reset a player to neutral
     * @param name The player's name
     */
    public void resetToNeutral(String name) {
        setRelation(name, Relationship.NEUTRAL);
    }

    /**
     * Reset a player to neutral using supplier
     * @param name Supplier of the player's name
     */
    public void resetToNeutral(Supplier<String> name) {
        resetToNeutral(name.get());
    }

    /**
     * Gets all registered social profiles
     * @return Collection of all profiles
     */
    public Collection<SocialProfile> getAllProfiles() {
        return this;
    }

    /**
     * Gets the number of tracked players
     * @return The profile count
     */
    public int getProfileCount() {
        return this.size();
    }

    /**
     * Clears all profiles and posts remove events for each
     */
    @Override
    public void clear() {
        // Post remove events for all profiles before clearing
        new ArrayList<>(this).forEach(profile ->
                Leapfrog. EVENT_BUS.post(new RemoveSocialProfileEvent(profile))
        );
        super.clear();
    }
}