package dev.px.leapfrog.Util.File.Impl;

import dev.px.leapfrog.Leapfrog;
import dev. px.leapfrog. Util.ADT.EntityTracker.Social. Relationship;
import dev.px. leapfrog.Util. ADT.EntityTracker.Social.SocialProfile;
import dev.px.leapfrog. Util.File.File;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public class SocialConfig extends File {

    public SocialConfig() {
        super("social", "Data", false);
    }

    @Override
    public void save() {
        if (Leapfrog. SOCIAL != null && ! Leapfrog.SOCIAL. isEmpty()) {
            JsonArray profilesArray = new JsonArray();

            for (SocialProfile profile :  Leapfrog.SOCIAL. getAllProfiles()) {
                JsonObject profileObj = new JsonObject();
                profileObj.addProperty("name", profile.getName());
                profileObj. addProperty("relationship", profile.getRelation().name());
                profilesArray.add(profileObj);
            }

            config.add("profiles", profilesArray);
            write();
        } else {
            // If empty, still write an empty array to clear the file
            config.add("profiles", new JsonArray());
            write();
        }
    }

    @Override
    public void load() {
        if (Leapfrog.SOCIAL == null) return;

        // Clear existing profiles before loading
        Leapfrog.SOCIAL.clear();

        if (config.has("profiles")) {
            JsonArray profilesArray = config.getAsJsonArray("profiles");

            for (JsonElement element : profilesArray) {
                JsonObject profileObj = element.getAsJsonObject();

                String name = profileObj.get("name").getAsString();
                String relationshipStr = profileObj.get("relationship").getAsString();

                try {
                    Relationship relationship = Relationship.valueOf(relationshipStr);
                    SocialProfile profile = new SocialProfile(name, relationship);

                    // Use register to add the profile (handles duplicates)
                    if (!Leapfrog. SOCIAL.isTracked(name)) {
                        Leapfrog.SOCIAL.register(profile);
                    }
                } catch (IllegalArgumentException e) {
                    Leapfrog.LOGGER.warn("Failed to load social profile: " + name + " with invalid relationship: " + relationshipStr, e);
                } catch (Exception e) {
                    Leapfrog. LOGGER.warn("Failed to load social profile: " + name, e);
                }
            }

            Leapfrog.LOGGER.info("Loaded " + Leapfrog. SOCIAL.getProfileCount() + " social profiles");
        }
    }
}