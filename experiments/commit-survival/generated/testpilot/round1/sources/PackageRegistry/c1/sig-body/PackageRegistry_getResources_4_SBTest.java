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

public class PackageRegistry_getResources_4_SBTest {

    @Test
    public void testGetResources() {
        // getResources() only works on the internal state of the registry, therefore mocked
        // collaborators are sufficient to exercise the method under test.
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        final IResourceUtilities resourceUtilities = Mockito.mock(IResourceUtilities.class);
        final PackageRegistry packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);

        // A package that has never been registered with the registry.
        final IFhirPackage fhirPackage = Mockito.mock(IFhirPackage.class);
        Mockito.when(fhirPackage.getName()).thenReturn("unknown-package");

        try {
            packageRegistry.getResources(FhirResourceType.Patient, fhirPackage);
            fail("Expected an IllegalArgumentException because the package has not been registered");
        } catch (IllegalArgumentException e) {
            // The registry must point out the offending package by name.
            assertThat(e.getMessage(), Matchers.containsString("unknown-package"));
        }

        Mockito.verify(fhirPackage).getName();
    }
}
