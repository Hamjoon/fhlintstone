// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.util.List;

import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.packages.PackageRegistry
// public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage)
public class PackageRegistry_getResources_3_STest {

    @Test
    public void testGetResources() {
        // --- given ---------------------------------------------------------
        IResourceUtilities resourceUtilities = Mockito.mock(IResourceUtilities.class);
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        // the constructor expects the context provider first
        PackageRegistry registry = new PackageRegistry(contextProvider, resourceUtilities);

        // a package that does not contribute any resource of its own
        IFhirPackage fhirPackage = Mockito.mock(IFhirPackage.class);

        // --- when ----------------------------------------------------------
        List<?> resources = registry.getResources(fhirPackage);

        // --- then ----------------------------------------------------------
        // the contract of PackageRegistry#getResources is to always deliver a
        // (possibly empty) immutable list - never a null reference
        assertNotNull("PackageRegistry#getResources must never return null", resources);

        assertTrue("getResources has to return a list of resources",
                resources instanceof List);

        assertThat("an empty package must not yield any resource",
                resources.size(), Matchers.is(0));

        // the registry must not swallow the handed over package
        Mockito.verifyNoMoreInteractions(resourceUtilities, contextProvider);
    }
}
