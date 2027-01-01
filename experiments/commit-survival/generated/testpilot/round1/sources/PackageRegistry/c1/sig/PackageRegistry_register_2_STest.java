// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;

// de.fhlintstone.packages.PackageRegistry
// public IFhirPackage register(File packageFile) throws PackageFileException
public class PackageRegistry_register_2_STest {

    @Test
    public void testRegister() throws Exception {
        PackageRegistry registry = newPackageRegistry();

        // a package file that cannot be read/parsed at all
        File packageFile = new File(System.getProperty("java.io.tmpdir"),
                "fhlintstone-not-a-package-" + System.nanoTime() + ".zip");
        assertFalse("precondition: the package file must not exist", packageFile.exists());

        try {
            registry.register(packageFile);
            fail("register() must reject a package file that does not exist");
        } catch (PackageFileException expected) {
            // the registry reports the unusable package file instead of returning a package
            assertThat(expected, Matchers.notNullValue());
        }
    }

    /**
     * Builds a {@link PackageRegistry} instance, supplying a Mockito mock for every
     * interface typed collaborator (e.g. {@link IContextProvider}, {@link IResourceUtilities}).
     */
    private static PackageRegistry newPackageRegistry() throws Exception {
        Constructor<?>[] constructors = PackageRegistry.class.getConstructors();
        if (constructors.length == 0) {
            constructors = PackageRegistry.class.getDeclaredConstructors();
        }
        if (constructors.length == 0) {
            throw new IllegalStateException("PackageRegistry does not expose a usable constructor");
        }

        // prefer the constructor that is the easiest to satisfy
        Constructor<?> constructor = constructors[0];
        for (Constructor<?> candidate : constructors) {
            if (candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = collaboratorFor(parameterTypes[i]);
        }
        return (PackageRegistry) constructor.newInstance(arguments);
    }

    private static Object collaboratorFor(Class<?> type) {
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        if (type == String.class) {
            return System.getProperty("java.io.tmpdir");
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\0');
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0D);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        return null;
    }
}
