// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;

public class PackageRegistry_getResources_3_SBTest {

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Test
    public void testGetResources() throws Exception {
        // Build the registry under test without depending on its exact constructor signature.
        final PackageRegistry registry = createRegistry();
        assertNotNull("A PackageRegistry instance is required for this test", registry);

        // Resolve the signature of getResources(..) dynamically so that the test does not depend
        // on the (possibly relocated/renamed) package abstraction type.
        final Method getResources = findGetResources(registry.getClass());
        assertNotNull("PackageRegistry must provide a getResources(..) method", getResources);

        final Class<?>[] parameterTypes = getResources.getParameterTypes();
        assertEquals("getResources(..) is expected to take exactly one argument", 1, parameterTypes.length);

        // A package that was never handed to the registry must not be resolvable.
        final Class<?> packageType = parameterTypes[0];
        assertFalse("the argument of getResources(..) must be a reference type", packageType.isPrimitive());

        final Object unregisteredPackage = mock((Class) packageType);

        try {
            getResources.invoke(registry, unregisteredPackage);
            fail("getResources() must reject a package that has not been registered");
        } catch (InvocationTargetException thrown) {
            final Throwable cause = thrown.getCause();
            assertTrue("getResources() must throw an IllegalArgumentException but threw " + cause,
                    cause instanceof IllegalArgumentException);
            // The contract of getResources(): unknown packages lead to an IllegalArgumentException
            // whose message states that the package has not been registered.
            assertThat(String.valueOf(cause.getMessage()), containsString("has not been registered"));
        }

        // The package identity is inspected while reporting the failure.
        boolean nameWasRequested = false;
        for (org.mockito.invocation.Invocation invocation : mockingDetails(unregisteredPackage).getInvocations()) {
            if ("getName".equals(invocation.getMethod().getName())) {
                nameWasRequested = true;
                break;
            }
        }
        assertTrue("the package identity must be inspected while reporting the failure", nameWasRequested);
    }

    /**
     * Locates the {@code getResources(..)} method, preferring an overload that accepts a single
     * interface (i.e. the package abstraction).
     */
    private static Method findGetResources(final Class<?> type) {
        Method fallback = null;
        for (final Method method : type.getMethods()) {
            if (!"getResources".equals(method.getName())) {
                continue;
            }
            final Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 1 && parameters[0].isInterface()) {
                return method;
            }
            if (fallback == null) {
                fallback = method;
            }
        }
        return fallback;
    }

    /**
     * Creates a {@link PackageRegistry} instance, preferring the constructor with the fewest
     * parameters and supplying mocks/defaults for every remaining parameter.
     */
    private static PackageRegistry createRegistry() {
        final List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(PackageRegistry.class.getDeclaredConstructors()));
        constructors.sort((left, right) -> Integer.compare(left.getParameterCount(), right.getParameterCount()));

        for (final Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            try {
                return (PackageRegistry) constructor.newInstance(argumentsFor(constructor.getParameterTypes()));
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // this constructor cannot be satisfied - try the next one
            }
        }
        return null;
    }

    private static Object[] argumentsFor(final Class<?>[] parameterTypes) {
        final Object[] arguments = new Object[parameterTypes.length];
        for (int index = 0; index < parameterTypes.length; index++) {
            arguments[index] = argumentFor(parameterTypes[index]);
        }
        return arguments;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object argumentFor(final Class<?> type) {
        if (!type.isPrimitive()) {
            try {
                return mock((Class) type);
            } catch (RuntimeException ignored) {
                return null;
            }
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf('\u0000');
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        return Double.valueOf(0d);
    }
}
