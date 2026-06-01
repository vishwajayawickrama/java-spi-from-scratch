package org.scratch.spi;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class MyServiceLoader {

    /**
     * Loads all implementations of the given service interface.
     *
     * @param service the service interface class
     * @param <T> the service type
     * @return a list containing discovered service implementations
     */
    public static <T> List<T> load(Class<T> service) throws IOException {
        String resourcePath = "META-INF/services/" + service.getName();

        ClassLoader classLoader =
                Thread.currentThread().getContextClassLoader();

        Enumeration<URL> resources =
                classLoader.getResources(resourcePath);

        List<String> classNames = new ArrayList<>();

        while (resources.hasMoreElements()) {
            URL url = resources.nextElement();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(url.openStream(), StandardCharsets.UTF_8))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    line = line.trim();

                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }

                    classNames.add(line);
                }
            }
        }

        List<T> instances = new ArrayList<>();

        for (String className : classNames) {
            try {
                Class<?> implClass =
                        Class.forName(className, true, classLoader);

                if (!service.isAssignableFrom(implClass)) {
                    throw new IllegalArgumentException(
                            className + " does not implement " + service.getName());
                }

                T instance = service.cast(
                        implClass.getDeclaredConstructor().newInstance());

                instances.add(instance);

            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(
                        "Failed to load service implementation: " + className, e);
            }
        }

        return instances;
    }
}