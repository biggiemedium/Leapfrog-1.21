package dev.px.leapfrog.Util.Release;

/**
 * Handles application release state and provides a clean API for
 * determining if modules should be loaded based on their annotations.
 */
public class ReleaseHandler {

    private static ReleaseHandler instance;
    private Release release;

    private ReleaseHandler() {

    }

    /**
     * Gets the singleton instance of the ReleaseHandler
     *
     * @return The ReleaseHandler instance
     */
    public static ReleaseHandler getInstance() {
        if (instance == null) {
            instance = new ReleaseHandler();
        }
        return instance;
    }

    /**
     * Gets the current release state
     *
     * @return The current release state
     */
    public Release getRelease() {
        return release;
    }

    public ReleaseHandler setRelease(Release release) {
        this.release = release;
        return this;
    }

    /**
     * Determines if a class should be loaded based on its annotations and the current release state.
     *
     * @param clazz The class to check
     * @return true if the class should be loaded, false otherwise
     */
    public boolean shouldLoad(Class<?> clazz) {
        if (release == Release.RELEASE) {
            return !clazz.isAnnotationPresent(Development.class) && !clazz.isAnnotationPresent(Beta.class);
        } else if (release == Release.BETA) {
            return !clazz.isAnnotationPresent(Development.class);
        }
        // In DEVELOPMENT mode, load all modules
        return true;
    }

    /**
     * Returns a log message explaining why a module was skipped
     *
     * @param className The name of the class/module that was skipped
     * @return A descriptive message about why the module was skipped
     */
    public String getSkipMessage(Class<?> clazz, String moduleName) {
        if (release == Release.RELEASE && clazz.isAnnotationPresent(Development.class)) {
            return "Skipping development module: " + moduleName;
        } else if (release == Release.RELEASE && clazz.isAnnotationPresent(Beta.class)) {
            return "Skipping beta module: " + moduleName;
        } else if (release == Release.BETA && clazz.isAnnotationPresent(Development.class)) {
            return "Skipping development module: " + moduleName;
        }
        return "Skipping module due to release restrictions: " + moduleName;
    }

    /**
     * Initializes the ReleaseHandler with the specified release state.
     * This is a convenience method for one-line setup.
     *
     * @param release The release state to initialize with
     * @return The configured ReleaseHandler instance
     */
    public static ReleaseHandler initialize(Release release) {
        return getInstance().setRelease(release);
    }


    /**
     * Returns true if currently in development mode
     */
    public boolean isDevelopment() {
        return release == Release.DEVELOPMENT;
    }

    /**
     * Returns true if currently in beta mode
     */
    public boolean isBeta() {
        return release == Release.BETA;
    }

    /**
     * Returns true if currently in release mode
     */
    public boolean isRelease() {
        return release == Release.RELEASE;
    }

    /**
     * Builder method for creating a ReleaseHandler instance
     * @return A new ReleaseHandler instance
     */
    public static ReleaseHandler build() {
        return getInstance();
    }
}
