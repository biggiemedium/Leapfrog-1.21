package dev.px.leapfrog.Util.Math;

/**
 * Chunk-based Boustrophedon (serpentine) traversal.
 * <p>
 * Traverses a rectangular region row-by-row, alternating direction each row.
 * https://arxiv.org/html/2309.09882v2#:~:text=Boustrophedon%20path%20plans%20involve%20traversing,transect%20the%20area%20of%20interest.
 * <p>
 * Example (top-down):
 * -> -> -> ->
 * <- <- <- <-
 * -> -> -> ->
 */
public class BoustrophedonTraversal {

    private final int minChunkX;
    private final int maxChunkX;
    private final int minChunkZ;
    private final int maxChunkZ;

    private int currentChunkX;
    private int currentChunkZ;

    private boolean forward; // true = +X, false = -X
    private boolean finished;

    public BoustrophedonTraversal(int minChunkX, int maxChunkX, int minChunkZ, int maxChunkZ) {
        this.minChunkX = minChunkX;
        this.maxChunkX = maxChunkX;
        this.minChunkZ = minChunkZ;
        this.maxChunkZ = maxChunkZ;

        // Start top-left (or top-right depending on preference)
        this.currentChunkX = minChunkX;
        this.currentChunkZ = maxChunkZ;
        this.forward = true;
        this.finished = false;
    }

    /**
     * @return true if traversal has completed the entire region
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Current chunk X
     */
    public int getChunkX() {
        return currentChunkX;
    }

    /**
     * Current chunk Z
     */
    public int getChunkZ() {
        return currentChunkZ;
    }

    /**
     * Advances to the next chunk in the traversal.
     * Safe to call every tick or on demand.
     */
    public void advance() {
        if (finished) return;

        if (forward) {
            if (currentChunkX < maxChunkX) {
                currentChunkX++;
                return;
            }
        } else {
            if (currentChunkX > minChunkX) {
                currentChunkX--;
                return;
            }
        }

        // End of row reached -> move down one row
        currentChunkZ--;

        if (currentChunkZ < minChunkZ) {
            finished = true;
            return;
        }

        // Flip direction
        forward = !forward;

        // Snap X to row start
        currentChunkX = forward ? minChunkX : maxChunkX;
    }

    /**
     * Useful for persistence / HUD display
     */
    public int getProgressIndex() {
        int width = (maxChunkX - minChunkX) + 1;
        int row = (maxChunkZ - currentChunkZ);
        int col = forward
                ? (currentChunkX - minChunkX)
                : (maxChunkX - currentChunkX);

        return row * width + col;
    }
}
