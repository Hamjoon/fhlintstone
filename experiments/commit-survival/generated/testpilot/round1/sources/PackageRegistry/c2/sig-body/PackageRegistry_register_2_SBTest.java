// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;

public class PackageRegistry_register_2_SBTest {

    @Test
    public void testRegister() {
        // Build a partially mocked registry so that the *real* implementation of
        // register(File) is executed, without having to provide the registry's
        // own collaborators.
        final PackageRegistry registry = mock(PackageRegistry.class, CALLS_REAL_METHODS);
        assertNotNull(registry);

        // A file that does not exist (and therefore can neither be read nor be a
        // regular file) must never be accepted as a package file.
        final File packageFile = new File(
                System.getProperty("java.io.tmpdir"),
                "not-a-valid-package-" + System.nanoTime() + ".tar.gz");
        assertFalse("Test setup is invalid: the file must not exist.", packageFile.exists());

        try {
            final Object result = registry.register(packageFile);
            fail("Expected a PackageFileException for the missing package file, but got: " + result);
        } catch (final PackageFileException e) {
            assertNotNull("The exception must carry a message.", e.getMessage());
            assertTrue("The exception message should refer to the offending file, but was: " + e.getMessage(),
                    e.getMessage().contains(packageFile.getAbsolutePath()));
        }
    }
}
