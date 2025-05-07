package dev.px.leapfrog.Event.Render.Shaders;

import dev.px.leapfrog.Event.Event;
import net.minecraft.entity.Entity;

import java.awt.*;

public class RenderEntityOutlineEvent extends Event {

    private final Entity entity;
    private boolean shouldOutline = false;
    private Color outlineColor = Color.WHITE;

    public RenderEntityOutlineEvent(Entity entity) {
        this.entity = entity;
    }

    /**
     * Get the entity being rendered
     */
    public Entity getEntity() {
        return entity;
    }

    /**
     * Check if this entity should be outlined
     */
    public boolean shouldOutline() {
        return shouldOutline;
    }

    /**
     * Set whether this entity should be outlined
     */
    public void setShouldOutline(boolean shouldOutline) {
        this.shouldOutline = shouldOutline;
    }

    /**
     * Get the outline color for this entity
     */
    public Color getOutlineColor() {
        return outlineColor;
    }

    /**
     * Set the outline color for this entity
     */
    public void setOutlineColor(Color outlineColor) {
        this.outlineColor = outlineColor;
    }
}
