package de.fhlintstone.packages;

// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;
import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Comparator;

public class PackageRegistry_register_2_SBTest {

    @Test
    public void testRegister() throws Exception {
        // Create the registry without depending on the concrete constructor signature:
        // use the constructor with the fewest (mockable) parameters.
        final Constructor<?> constructor = Arrays.stream(PackageRegistry.class.getDeclaredConstructors())
                .filter(c -> Arrays.stream(c.getParameterTypes()).noneMatch(Class::isPrimitive))
                .min(Comparator.comparingInt(Constructor::getParameterCount))
                .orElseThrow(() -> new IllegalStateException("PackageRegistry does not declare a usable constructor"));
        constructor.setAccessible(true);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = Mockito.mock(parameterTypes[i]);
        }

        final PackageRegistry registry = (PackageRegistry) constructor.newInstance(arguments);
        assertNotNull("The package registry under test must be created", registry);

        // 1) a file that does not exist can not be registered
        final File missingFile = new File(
                System.getProperty("java.io.tmpdir"),
                "not-a-package-" + System.nanoTime() + ".tar.gz");
        assertFalse("Precondition: the test file must not exist", missingFile.exists());

        try {
            registry.register(missingFile);
            fail("Expected a PackageFileException because " + missingFile + " does not exist");
        } catch (final PackageFileException e) {
            assertThat(e.getMessage(), Matchers.containsString("is not a file or could not be read"));
            assertThat(e.getMessage(), Matchers.containsString(missingFile.getAbsolutePath()));
        }

        // 2) a directory is not a package file either
        final File directory = new File(System.getProperty("java.io.tmpdir"));
        assertTrue("Precondition: the test path must be a directory", directory.isDirectory());

        try {
            registry.register(directory);
            fail("Expected a PackageFileException because " + directory + " is a directory");
        } catch (final PackageFileException e) {
            assertThat(e.getMessage(), Matchers.containsString("is not a file or could not be read"));
        }
    }
}
