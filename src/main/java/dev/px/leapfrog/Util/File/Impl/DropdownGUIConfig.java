package dev.px.leapfrog.Util.File.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.GUI.DropdownGUI.DropdownGUI;
import dev.px.leapfrog.Util.File.File;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;

public class DropdownGUIConfig extends File {

    public DropdownGUIConfig() {
        super("DropdownGUI", "UI");
    }

    @Override
    public void save() {
        if(Leapfrog.EVENT == null || Leapfrog.EVENT.DROPDOWNGUI == null ||
                Leapfrog.EVENT.DROPDOWNGUI.masterContainer == null) {
            return;
        }

        writeValue("Master X", Leapfrog.EVENT.DROPDOWNGUI.masterContainer.getPosition().x);
        writeValue("Master Y", Leapfrog.EVENT.DROPDOWNGUI.masterContainer.getPosition().y);

        writeValue("Element X", Leapfrog.EVENT.DROPDOWNGUI.masterContainer.elementCategory.getPosition().x);
        writeValue("Element Y", Leapfrog.EVENT.DROPDOWNGUI.masterContainer.elementCategory.getPosition().y);

        // Save module category positions and expansion state
        Leapfrog.EVENT.DROPDOWNGUI.masterContainer.moduleCategories.forEach((k, v) -> {
            writeValue(k.name() + " X", v.getPosition().x);
            writeValue(k.name() + " Y", v.getPosition().y);
            writeValue(k.name() + " Open", v.isExpanded());
        });
    }

    @Override
    public void load() {
        /**
         * Do nothing here
         */
    }

    /**
     * Apply configuration to the dropdown GUI
     */
    public void applyConfig() {
        if(Leapfrog.EVENT == null || Leapfrog.EVENT.DROPDOWNGUI == null ||
                Leapfrog.EVENT.DROPDOWNGUI.masterContainer == null) {
            return;
        }

        // Apply master container position
        double masterX = readDouble("Master X", Leapfrog.EVENT.DROPDOWNGUI.masterContainer.getPosition().x);
        double masterY = readDouble("Master Y", Leapfrog.EVENT.DROPDOWNGUI.masterContainer.getPosition().y);
        Leapfrog.EVENT.DROPDOWNGUI.masterContainer.setPosition(new Vec2d(masterX, masterY));

        // Apply element category position
        double elementX = readDouble("Element X", Leapfrog.EVENT.DROPDOWNGUI.masterContainer.elementCategory.getPosition().x);
        double elementY = readDouble("Element Y", Leapfrog.EVENT.DROPDOWNGUI.masterContainer.elementCategory.getPosition().y);
        Leapfrog.EVENT.DROPDOWNGUI.masterContainer.elementCategory.setPosition(new Vec2d(elementX, elementY));

        // Apply module category positions and expansion states
        Leapfrog.EVENT.DROPDOWNGUI.masterContainer.moduleCategories.forEach((k, v) -> {
            // Get position from config
            double x = readDouble(k.name() + " X", v.getPosition().x);
            double y = readDouble(k.name() + " Y", v.getPosition().y);
            v.setPosition(new Vec2d(x, y));

            boolean isOpen = readBoolean(k.name() + " Open", false);
            if (isOpen) {
                v.setExpandedImmediate(true);
            } else {
                v.setExpanded(false);
                v.getExpandAnimation().setState(false);
            }
        });
    }
}
