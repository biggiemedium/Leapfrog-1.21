package dev.px.leapfrog.Util.Release;

import java.util.HashMap;
import java.util.Map;

public class ReleaseUtil {

    private static final Map<Release, Class<?>> releaseAnnotationMap = new HashMap<>();

    static {
        releaseAnnotationMap.put(Release.DEVELOPMENT, Development.class);
        releaseAnnotationMap.put(Release.BETA, Beta.class);
    }

    public static boolean isAnnotationType(Class<?> clazz, Release... releases) {
        for (Release release : releases) {
            Class<?> annotationClass = releaseAnnotationMap.get(release);
            if (annotationClass != null && clazz.isAnnotationPresent(annotationClass.asSubclass(java.lang.annotation.Annotation.class))) {
                return true;
            }
        }
        return false;
    }

}
