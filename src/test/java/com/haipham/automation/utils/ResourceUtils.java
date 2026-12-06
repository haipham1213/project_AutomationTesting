package com.haipham.automation.utils;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ResourceUtils {

    private ResourceUtils() {
    }

    /** Absolute path of a file in src/test/resources (needed for file uploads). */
    public static String absolutePath(String resource) {
        URL url = ResourceUtils.class.getClassLoader().getResource(resource);
        if (url == null) {
            throw new IllegalStateException("Resource not found: " + resource);
        }
        try {
            Path path = Paths.get(url.toURI());
            return path.toAbsolutePath().toString();
        } catch (URISyntaxException e) {
            throw new IllegalStateException("Invalid resource path: " + resource, e);
        }
    }
}
