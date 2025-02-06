package dev.px.leapfrog.UI.Layout;

import dev.px.leapfrog.UI.Containers.AbstractComponent;

import java.util.List;

public interface LayoutManager {
    int[] getOptimalDiemension(List<AbstractComponent> components, int maxWidth);

    Layout buildLayout(List<AbstractComponent> components, int width, int height);
}
