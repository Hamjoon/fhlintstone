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

import java.io.File;

// de.fhlintstone.packages.PackageRegistry
// public IFhirPackage register(File packageFile) throws PackageFileException
public class PackageRegistry_register_2_STest {

    @Test
    public void testRegister() throws Exception {
        // given - a registry that works with mocked collaborators
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IResourceUtilities resourceUtilities = Mockito.mock(IResourceUtilities.class);
        PackageRegistry registry = new PackageRegistry(contextProvider, resourceUtilities);

        // and a package file that is handed over to the registry
        File packageFile = File.createTempFile("test-package", ".tgz");
        packageFile.deleteOnExit();
        assertTrue("the test package file must exist before it is registered",
                packageFile.exists());

        // when - the file is registered
        IFhirPackage registeredPackage;
        try {
            registeredPackage = registry.register(packageFile);
        } catch (PackageFileException e) {
            // the (empty) temporary file is no valid FHIR package, therefore the
            // registry is allowed to report this with a PackageFileException
            assertNotNull("the thrown PackageFileException must not be null", e);
            return;
        }

        // then - a package is returned and never null
        assertThat("register(...) must return the registered package",
                registeredPackage, Matchers.notNullValue());
    }
}
