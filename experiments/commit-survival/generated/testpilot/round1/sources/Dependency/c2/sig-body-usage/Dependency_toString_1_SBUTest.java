// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.Dependency;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class Dependency_toString_1_SBUTest {

    @Test
    public void testToString() throws Exception {
        // Create an instance of the class under test without relying on a specific
        // public constructor signature.
        final Dependency dependency = newDependency();

        // Provide the referenced resources so that getResourceURI() can be called.
        final Object dependent = newResource(Dependency.class, "dependent", "dependent-uri");
        final Object dependencyResource = newResource(Dependency.class, "dependency", "dependency-uri");

        setField(dependency, "dependent", dependent);
        setField(dependency, "dependency", dependencyResource);

        final String result = dependency.toString();

        assertNotNull("toString() must never return null", result);
        assertThat(result, Matchers.startsWith("Dependency [dependent="));
        assertThat(result, Matchers.containsString(", dependency="));
        assertThat(result, Matchers.containsString(", origin="));
        assertThat(result, Matchers.endsWith("]"));

        // If the resource URIs could be stubbed, verify that they are rendered.
        final String dependentUri = readResourceURI(dependent);
        final String dependencyUri = readResourceURI(dependencyResource);
        if (dependentUri != null && dependencyUri != null) {
            assertThat(result, Matchers.containsString("dependent=" + dependentUri));
            assertThat(result, Matchers.containsString("dependency=" + dependencyUri));
        }
    }

    private static Dependency newDependency() {
        try {
            final Constructor<Dependency> constructor = Dependency.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final ReflectiveOperationException ignored) {
            // Fall back to an instance created without invoking a constructor.
            return Mockito.mock(Dependency.class, Mockito.CALLS_REAL_METHODS);
        }
    }

    private static Object newResource(final Class<?> owner, final String fieldName, final String uri)
            throws Exception {
        final Class<?> type = findField(owner, fieldName).getType();
        final Object resource = Mockito.mock(type);
        try {
            final Method getter = type.getMethod("getResourceURI");
            Mockito.when(getter.invoke(resource)).thenReturn(uri);
        } catch (final RuntimeException | ReflectiveOperationException ignored) {
            // Keep the default answer if the resource does not expose a String based URI.
        }
        return resource;
    }

    private static String readResourceURI(final Object resource) {
        try {
            final Method getter = resource.getClass().getMethod("getResourceURI");
            final Object value = getter.invoke(resource);
            return value == null ? null : value.toString();
        } catch (final ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private static void setField(final Object target, final String name, final Object value) throws Exception {
        final Field field = findField(target.getClass(), name);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static Field findField(final Class<?> type, final String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (final NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
