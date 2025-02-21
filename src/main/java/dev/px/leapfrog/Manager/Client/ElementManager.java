package dev.px.leapfrog.Manager.Client;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.Impl.TestElement;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.Util.Release.Release;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

/**
 * @author PX
 * @created 2025-02-21
 */
public class ElementManager extends ArrayList<Element> implements Global {

    private static final float SNAP_STRENGTH = 10.0f;
    private Element draggedElement = null;
    private Vec2d dragOffset = null;

    private record SnapResult(Element element, Element.SnapDirection direction) {}
    private record SnapCandidate(Element element, Element.SnapDirection direction, float distance) {}

    public ElementManager() {
        register(new TestElement());
    }

    /**
     * Registers a new element with validation checks
     * @param element The element to register
     * @throws IllegalArgumentException if element is null or already registered
     */
    public void register(Element element) {
        if (element == null) {
            throw new IllegalArgumentException("Element cannot be null.");
        }

        if (this.stream().anyMatch(e -> e.getName().equalsIgnoreCase(element.getName()))) {
            throw new IllegalArgumentException("Element already registered: " + element.getName());
        }

        if (Leapfrog.RELEASE == Release.RELEASE && element.getClass().isAnnotationPresent(Development.class)) {
            Leapfrog.LOGGER.info("Skipping development element: " + element.getName());
            return;
        }

        this.add(element);
        Leapfrog.LOGGER.info("Registered element: " + element.getName());
        Leapfrog.EVENT_BUS.register(element);
    }

    /**
     * Unregisters an element and removes its event listeners
     * @param element The element to unregister
     */
    public void unregister(Element element) {
        if (element != null) {
            this.remove(element);
            Leapfrog.EVENT_BUS.unregister(element);
            Leapfrog.LOGGER.info("Unregistered element: " + element.getName());
        }
    }

    @Subscribe
    public void onRender2D(Render2DEvent event) {
        MatrixStack matrices = event.getMatrixStack();
        Vec2d mousePos = event.getMousePosition();

        matrices.push();

        Optional.ofNullable(draggedElement)
                .filter(element -> mc.mouse.wasLeftButtonClicked())
                .ifPresent(element -> {
                    Vec2d newPos = mousePos.subtract(dragOffset);
                    updateElementPosition(element, newPos);
                });

        if (!mc.mouse.wasLeftButtonClicked()) {
            draggedElement = null;
            dragOffset = null;
        }

        this.stream()
                .filter(Element::isVisible)
                .forEach(element -> {
                    matrices.push();
                    element.render(mousePos, event.getPartialTicks());
                    matrices.pop();
                });

        matrices.pop();
    }

    /**
     * Handles mouse click events for elements
     * @param mousePos Current mouse position
     * @param button Mouse button that was clicked
     */
    public void handleMouseClick(Vec2d mousePos, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            getElementAtPosition(mousePos).ifPresent(element -> {
                draggedElement = element;
                dragOffset = mousePos.subtract(element.getPosition());
            });
        }
    }

    /**
     * Handles mouse release events
     * @param button Mouse button that was released
     */
    public void handleMouseRelease(int button) {
        if (button == 0) {
            draggedElement = null;
            dragOffset = null;
        }
    }

    /**
     * Updates the position of an element with snapping behavior
     * @param element The element to update
     * @param newPosition The new position to move to
     */
    public void updateElementPosition(Element element, Vec2d newPosition) {
        if (!isValidElement(element) || !isPositionValid(element, newPosition)) {
            return;
        }

        findSnapTarget(element, newPosition).ifPresentOrElse(
                snapResult -> element.setSnapTarget(snapResult.element(), snapResult.direction()),
                () -> {
                    element.setSnapTarget(null, null);
                    element.setPosition(newPosition);
                }
        );
    }

    /**
     * Gets an element by its class type
     * @param clazz The class of the element to find
     * @return The element if found, null otherwise
     */
    public <T extends Element> T getElementByClass(Class<T> clazz) {
        return this.stream()
                .filter(clazz::isInstance)
                .map(clazz::cast)
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets all elements of a specific class type
     * @param clazz The class of elements to find
     * @return Collection of matching elements
     */
    public <T extends Element> Collection<T> getElementsByClass(Class<T> clazz) {
        return this.stream()
                .filter(clazz::isInstance)
                .map(clazz::cast)
                .toList();
    }

    /**
     * Gets an element by its name
     * @param name The name of the element to find
     * @return Optional containing the element if found
     */
    public Optional<Element> getElement(String name) {
        return this.stream()
                .filter(e -> e.getName().equals(name))
                .findFirst();
    }

    /**
     * Gets the element at a specific position
     * @param position The position to check
     * @return Optional containing the element if one exists at the position
     */
    public Optional<Element> getElementAtPosition(Vec2d position) {
        return this.stream()
                .filter(Element::isVisible)
                .filter(element -> element.isHovered(position))
                .reduce((first, second) -> second); // Get the topmost element
    }

    /**
     * Gets all visible elements
     * @return Collection of visible elements
     */
    public Collection<Element> getVisibleElements() {
        return this.stream()
                .filter(Element::isVisible)
                .toList();
    }

    /**
     * Gets all elements
     * @return Collection of all elements
     */
    public Collection<Element> getAllElements() {
        return this;
    }

    /**
     * Checks if an element is visible
     * @param clazz The class of the element to check
     * @return true if the element is visible
     */
    public boolean isElementVisible(Class<? extends Element> clazz) {
        return this.stream()
                .filter(e -> e.getClass() == clazz)
                .findFirst()
                .map(Element::isVisible)
                .orElse(false);
    }

    private Optional<SnapResult> findSnapTarget(Element element, Vec2d newPosition) {
        return this.stream()
                .filter(other -> other != element)
                .filter(Element::isVisible)
                .flatMap(other -> getSnapCandidates(element, other, newPosition).stream())
                .filter(candidate -> candidate.distance < SNAP_STRENGTH)
                .min((c1, c2) -> Float.compare(c1.distance, c2.distance))
                .map(candidate -> new SnapResult(candidate.element, candidate.direction));
    }

    private ArrayList<SnapCandidate> getSnapCandidates(Element element, Element other, Vec2d newPosition) {
        ArrayList<SnapCandidate> candidates = new ArrayList<>();
        Vec2d elementDim = element.getDimensions();
        Vec2d otherPos = other.getPosition();
        Vec2d otherDim = other.getDimensions();

        // Left edge
        candidates.add(new SnapCandidate(
                other,
                Element.SnapDirection.LEFT,
                Math.abs((float) (newPosition.x + elementDim.x) - (float) otherPos.x)
        ));

        // Right edge
        candidates.add(new SnapCandidate(
                other,
                Element.SnapDirection.RIGHT,
                Math.abs((float) newPosition.x - (float) (otherPos.x + otherDim.x))
        ));

        // Top edge
        candidates.add(new SnapCandidate(
                other,
                Element.SnapDirection.TOP,
                Math.abs((float) (newPosition.y + elementDim.y) - (float) otherPos.y)
        ));

        // Bottom edge
        candidates.add(new SnapCandidate(
                other,
                Element.SnapDirection.BOTTOM,
                Math.abs((float) newPosition.y - (float) (otherPos.y + otherDim.y))
        ));

        return candidates;
    }

    private boolean isValidElement(Element element) {
        return element != null && this.contains(element);
    }

    private boolean isPositionValid(Element element, Vec2d position) {
        Vec2d screenDimensions = new Vec2d(mc.getWindow().getWidth(), mc.getWindow().getHeight());
        return position.x >= 0
                && position.y >= 0
                && position.x + element.getDimensions().x <= screenDimensions.x
                && position.y + element.getDimensions().y <= screenDimensions.y;
    }
}