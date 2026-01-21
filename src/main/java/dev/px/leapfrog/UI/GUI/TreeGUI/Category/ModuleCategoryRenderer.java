package dev.px.leapfrog.UI.GUI.TreeGUI.Category;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.SubType;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import org.lwjgl.nanovg.NanoVG;

import java.awt.Color;
import java.util.*;

/**
 * Renderer for Module category tree
 */
public class ModuleCategoryRenderer extends TreeCategoryRenderer {

    // Tree expansion state
    private Map<Type, Boolean> typeExpanded = new HashMap<>();
    private Map<String, Boolean> subTypeExpanded = new HashMap<>();
    private Map<Type, Animation> typeAnimations = new HashMap<>();
    private Map<String, Animation> subTypeAnimations = new HashMap<>();

    // Branch highlight animations
    private Map<Type, Animation> typeHighlightAnimations = new HashMap<>();
    private Map<String, Animation> subTypeHighlightAnimations = new HashMap<>();

    public ModuleCategoryRenderer() {
        for (Type type : Type.values()) {
            typeExpanded.put(type, false);
            typeAnimations.put(type, new Animation(250f, false, Easing.CUBIC_OUT));
            typeHighlightAnimations.put(type, new Animation(300f, false, Easing.CUBIC_OUT));
        }
    }

    @Override
    public void updateHighlightAnimations() {
        if (selectedItem instanceof Module) {
            Module selectedModule = (Module) selectedItem;
            Type selectedType = selectedModule.getType();
            SubType selectedSubType = selectedModule.getClass().getAnnotation(Module.ModuleInterface.class).subType();
            if (selectedSubType == SubType.NONE) {
                selectedSubType = selectedType.getDefaultSubType();
            }
            String selectedSubTypeKey = selectedType.name() + "_" + selectedSubType.name();

            boolean typeIsExpanded = typeExpanded.getOrDefault(selectedType, false);
            boolean subTypeIsExpanded = subTypeExpanded.getOrDefault(selectedSubTypeKey, false);

            // Update Type highlights
            for (Type type : Type.values()) {
                Animation highlightAnim = typeHighlightAnimations.get(type);
                highlightAnim.setState(type == selectedType && typeIsExpanded);
            }

            // Update SubType highlights
            for (String key : subTypeHighlightAnimations.keySet()) {
                Animation highlightAnim = subTypeHighlightAnimations.get(key);
                boolean shouldHighlight = key.equals(selectedSubTypeKey) && typeIsExpanded && subTypeIsExpanded;
                highlightAnim.setState(shouldHighlight);
            }
        } else {
            // Fade out all highlights
            for (Animation anim : typeHighlightAnimations.values()) {
                anim.setState(false);
            }
            for (Animation anim : subTypeHighlightAnimations.values()) {
                anim.setState(false);
            }
        }
    }

    @Override
    public double renderTree(double x, double currentY, double width, double clipTop, double clipBottom,
                             double mouseX, double mouseY) {
        Map<Type, Map<SubType, List<Module>>> tree = buildModuleTree();

        for (Type type : Type.values()) {
            if (!tree.containsKey(type)) continue;

            Map<SubType, List<Module>> subTypeMap = tree.get(type);
            boolean expanded = typeExpanded.getOrDefault(type, false);
            Animation typeAnim = typeAnimations.get(type);
            Animation typeHighlight = typeHighlightAnimations.get(type);

            if (isVisible(currentY, clipTop, clipBottom)) {
                renderTypeNode(x + PADDING, currentY, width - PADDING * 2, type, expanded,
                        isMouseOverRow(mouseX, mouseY, x, currentY, width), typeHighlight.getAnimationFactor());
            }
            currentY += ROW_HEIGHT;

            double expansionFactor = typeAnim.getAnimationFactor();
            if (expansionFactor > 0.01) {
                for (int i = 0; i < type.getSubTypes().length; i++) {
                    SubType subType = type.getSubTypes()[i];
                    if (!subTypeMap.containsKey(subType)) continue;

                    List<Module> modules = subTypeMap.get(subType);
                    String key = type.name() + "_" + subType.name();
                    boolean subExpanded = subTypeExpanded.getOrDefault(key, false);
                    Animation subAnim = subTypeAnimations.computeIfAbsent(key, k -> new Animation(250f, false, Easing.CUBIC_OUT));
                    Animation subHighlight = subTypeHighlightAnimations.computeIfAbsent(key, k -> new Animation(300f, false, Easing.CUBIC_OUT));

                    double rowHeight = ROW_HEIGHT * expansionFactor;
                    if (isVisible(currentY, clipTop, clipBottom) && rowHeight > 1) {
                        renderNode(x + PADDING, currentY, width - PADDING * 2, subType.getDisplayName(), 1, subExpanded,
                                isMouseOverRow(mouseX, mouseY, x, currentY, width), true, null,
                                i == type.getSubTypes().length - 1 && modules.isEmpty(), expansionFactor,
                                subHighlight.getAnimationFactor());
                    }
                    currentY += rowHeight;

                    double subExpansionFactor = subAnim.getAnimationFactor() * expansionFactor;
                    if (subExpansionFactor > 0.01) {
                        for (int j = 0; j < modules.size(); j++) {
                            Module module = modules.get(j);
                            double moduleRowHeight = ROW_HEIGHT * subExpansionFactor;

                            if (isVisible(currentY, clipTop, clipBottom) && moduleRowHeight > 1) {
                                renderNode(x + PADDING, currentY, width - PADDING * 2, module.getName(), 2, false,
                                        isMouseOverRow(mouseX, mouseY, x, currentY, width), false, module,
                                        j == modules.size() - 1, subExpansionFactor,
                                        subHighlight.getAnimationFactor());
                            }
                            currentY += moduleRowHeight;
                        }
                    }
                }
            }
        }
        return currentY;
    }

    /**
     * Render a Type node with its icon
     */
    private void renderTypeNode(double x, double y, double width, Type type, boolean expanded, boolean hovered, double highlightFactor) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();

        // Background
        if (hovered) {
            Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) ROW_HEIGHT, 3, ROW_HOVER);
        }

        double currentX = x;

        Color iconColor = highlightFactor > 0.01 ?
                blendColors(TEXT_DIM, accentMain, highlightFactor * 0.5) : TEXT_DIM;
        iconColor = hovered ? accentMain : iconColor;

        // Expand arrow - use dropdown. png
        int dropdownIcon = loadIcon("dropdown");
        if (dropdownIcon != 0) {
            Leapfrog.NANOVG.saveState();
            float iconX = (float) currentX;
            float iconY = (float) (y + ROW_HEIGHT / 2 - DROPDOWN_SIZE / 2);

            if (!expanded) {
                // Rotate 90 degrees right when collapsed
                Leapfrog.NANOVG.translate(iconX + DROPDOWN_SIZE / 2, iconY + DROPDOWN_SIZE / 2);
                Leapfrog.NANOVG.rotate((float) Math.toRadians(-90));
                drawIcon(dropdownIcon, -DROPDOWN_SIZE / 2, -DROPDOWN_SIZE / 2, DROPDOWN_SIZE, iconColor);
            } else {
                // Down (V) when expanded
                drawIcon(dropdownIcon, iconX, iconY, DROPDOWN_SIZE, iconColor);
            }

            Leapfrog.NANOVG.restoreState();
        } else {
            // Fallback to text icon
            Leapfrog.NANOVG.drawCenteredText(expanded ? "▾" : "▸", (float) currentX, (float) (y + ROW_HEIGHT / 2), 9, iconColor);
        }
        currentX += DROPDOWN_SIZE + 10;  // Move category text to the right of dropdown

        Color textColor = hovered ? TEXT_COLOR : TEXT_DIM;
        // Set alignment, draw text, then reset alignment
        long vg = Leapfrog.NANOVG.getContext();
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);
        Leapfrog.NANOVG.drawText(type.name(), (float) currentX, (float) (y + ROW_HEIGHT / 2), 11, textColor);
    }

    @Override
    public boolean handleTreeClick(double mouseX, double mouseY, double x, double currentY, double width, int button) {
        Map<Type, Map<SubType, List<Module>>> tree = buildModuleTree();

        for (Type type : Type.values()) {
            if (!tree.containsKey(type)) continue;

            if (isMouseOverRow(mouseX, mouseY, x, currentY, width)) {
                if (button == 0) toggleExpansion(type);
                return true;
            }
            currentY += ROW_HEIGHT;

            if (typeAnimations.get(type).getAnimationFactor() > 0.01) {
                double expansionFactor = typeAnimations.get(type).getAnimationFactor();
                for (SubType subType : type.getSubTypes()) {
                    if (!tree.get(type).containsKey(subType)) continue;

                    String key = type.name() + "_" + subType.name();
                    double rowHeight = ROW_HEIGHT * expansionFactor;
                    if (isMouseOverRow(mouseX, mouseY, x, currentY, width) && rowHeight > ROW_HEIGHT * 0.5) {
                        if (button == 0) toggleSubExpansion(key);
                        return true;
                    }
                    currentY += rowHeight;

                    Animation subAnim = subTypeAnimations.get(key);
                    if (subAnim != null && subAnim.getAnimationFactor() > 0.01) {
                        for (Module module : tree.get(type).get(subType)) {
                            double moduleHeight = ROW_HEIGHT * subAnim.getAnimationFactor() * expansionFactor;
                            if (isMouseOverRow(mouseX, mouseY, x, currentY, width) && moduleHeight > ROW_HEIGHT * 0.5) {
                                if (button == 1) {
                                    module.toggle();
                                } else if (button == 0) {
                                    selectedItem = module;
                                    if (contentPanel != null) {
                                        contentPanel.resetScroll();
                                    }
                                }
                                return true;
                            }
                            currentY += moduleHeight;
                        }
                    }
                }
            }
        }
        return false;
    }

    private void toggleExpansion(Type type) {
        boolean newState = !typeExpanded.getOrDefault(type, false);
        typeExpanded.put(type, newState);
        typeAnimations.get(type).setState(newState);
    }

    private void toggleSubExpansion(String key) {
        boolean newState = !subTypeExpanded.getOrDefault(key, false);
        subTypeExpanded.put(key, newState);
        subTypeAnimations.computeIfAbsent(key, k -> new Animation(250f, false, Easing.CUBIC_OUT)).setState(newState);
    }

    private Map<Type, Map<SubType, List<Module>>> buildModuleTree() {
        Map<Type, Map<SubType, List<Module>>> tree = new LinkedHashMap<>();
        for (Module module : Leapfrog.MODULE) {
            Type type = module.getType();
            SubType subType = module.getClass().getAnnotation(Module.ModuleInterface.class).subType();
            if (subType == SubType.NONE) subType = type.getDefaultSubType();
            tree.computeIfAbsent(type, k -> new LinkedHashMap<>())
                    .computeIfAbsent(subType, k -> new ArrayList<>()).add(module);
        }
        tree.values().forEach(m -> m.values().forEach(l -> l.sort(Comparator.comparing(Module::getName))));
        return tree;
    }
}