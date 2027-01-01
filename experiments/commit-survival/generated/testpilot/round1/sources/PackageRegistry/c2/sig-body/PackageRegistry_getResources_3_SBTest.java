// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.fhir.IFhirPackage;
import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;

public class PackageRegistry_getResources_3_SBTest {

    @Test
    public void testGetResources() {
        // Build the registry under test without depending on its exact constructor signature.
        final PackageRegistry registry = createRegistry();
        assertNotNull("A PackageRegistry instance is required for this test", registry);

        // A package that was never handed to the registry must not be resolvable.
        final IFhirPackage unregisteredPackage = mock(IFhirPackage.class);

        try {
            registry.getResources(unregisteredPackage);
            fail("getResources() must reject an IFhirPackage that has not been registered");
        } catch (IllegalArgumentException expected) {
            // The contract of getResources(): unknown packages lead to an IllegalArgumentException
            // whose message states that the package has not been registered.
            assertThat(expected.getMessage(), containsString("has not been registered"));
        }

        // The package identity is inspected while reporting the failure.
        verify(unregisteredPackage, atLeastOnce()).getName();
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

    private static Object argumentFor(final Class<?> type) {
        if (!type.isPrimitive()) {
            return mock(type);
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
