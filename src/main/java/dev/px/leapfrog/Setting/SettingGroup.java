package dev.px.leapfrog.Setting;

import java.util.function.BooleanSupplier;

/**
 * @author PX
 * @created 2026-01-20
 * <p>
 * A container for grouping related settings together.
 * Can be conditionally shown/hidden based on a parent setting's value.
 */
public class SettingGroup extends SettingHolder {

    private final String name;
    private final SettingHolder parent;
    private final BooleanSupplier hideIf;

    /**
     * Creates a setting group that is always visible
     */
    public SettingGroup(final String name, final SettingHolder parent) {
        this(name, parent, null);
    }

    /**
     * Creates a setting group with a conditional visibility
     */
    public SettingGroup(final String name, final SettingHolder parent, final BooleanSupplier hideIf) {
        super();
        this.name = name;
        this.parent = parent;
        this.hideIf = hideIf;

        // Register this group with the parent
        if (parent != null) {
            parent.getSettings().add(new SettingGroupWrapper(this));
        }
    }

    /**
     * Gets the name of this group
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the parent setting holder
     */
    public SettingHolder getParent() {
        return parent;
    }

    /**
     * Gets the condition for hiding this group
     */
    public BooleanSupplier getHideIf() {
        return hideIf;
    }

    /**
     * Checks if this group should be hidden
     */
    public boolean isHidden() {
        return hideIf != null && hideIf.getAsBoolean();
    }

    @Override
    protected void onEnable() {
        // Optional:  Add group-level enable logic
    }

    @Override
    protected void onDisable() {
        // Optional: Add group-level disable logic
    }

    /**
     * Wrapper class to represent a SettingGroup as a Setting
     * This allows groups to be stored in the parent's setting list
     */
    public static class SettingGroupWrapper extends Setting<SettingGroup> {

        private final SettingGroup group;

        public SettingGroupWrapper(SettingGroup group) {
            super(group.getName(), group.getParent(), group, group.getHideIf(), false);
            this.group = group;
        }

        @Override
        public java.util.List<Setting<?>> getSubValues() {
            return group.getSettings();
        }

        /**
         * Returns the wrapped group
         */
        public SettingGroup getGroup() {
            return group;
        }

        /**
         * Check if this wrapper represents a group
         */
        @Override
        public boolean isGroup() {
            return true;
        }
    }
}