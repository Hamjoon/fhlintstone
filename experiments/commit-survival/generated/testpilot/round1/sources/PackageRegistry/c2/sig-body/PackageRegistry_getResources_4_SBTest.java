// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

public class PackageRegistry_getResources_4_SBTest {

    private static final String UNREGISTERED_PACKAGE_NAME = "de.fhlintstone.test.not.registered";

    @Test
    public void testGetResources() throws Exception {
        // A freshly created registry knows nothing about any package, therefore every
        // package handed to getResources(..) is "not registered" and has to be rejected.
        final PackageRegistry registry = newPackageRegistry();

        final IFhirPackage fhirPackage = Mockito.mock(IFhirPackage.class);
        Mockito.when(fhirPackage.getName()).thenReturn(UNREGISTERED_PACKAGE_NAME);

        // The resource type is irrelevant here: the registry rejects unknown packages
        // before it ever filters its registered resources by resource type.
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> registry.getResources(null, fhirPackage));

        assertThat(exception.getMessage(), Matchers.containsString(UNREGISTERED_PACKAGE_NAME));
        assertThat(exception.getMessage(), Matchers.containsString("has not been registered"));
    }

    /**
     * Creates a {@link PackageRegistry} without depending on the exact constructor signature:
     * the smallest declared constructor is used and every parameter is filled with a
     * suitable dummy value (mocks for interfaces / non final classes, neutral values for
     * primitives, enums, arrays, ...).
     */
    private static PackageRegistry newPackageRegistry() throws Exception {
        final Constructor<?> constructor = shortestConstructor();
        constructor.setAccessible(true);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i]);
        }

        return (PackageRegistry) constructor.newInstance(arguments);
    }

    private static Constructor<?> shortestConstructor() {
        Constructor<?> result = null;
        for (final Constructor<?> constructor : PackageRegistry.class.getDeclaredConstructors()) {
            if (result == null || constructor.getParameterCount() < result.getParameterCount()) {
                result = constructor;
            }
        }
        return result;
    }

    private static Object createArgument(final Class<?> type) {
        if (type.isEnum()) {
            final Object[] constants = type.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0.0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0.0d);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\0');
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            return Mockito.mock(type);
        }
        return null;
    }
}
