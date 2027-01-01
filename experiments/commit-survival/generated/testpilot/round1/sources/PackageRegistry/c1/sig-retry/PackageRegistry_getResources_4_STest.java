// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.packages.PackageRegistry
// public PackageRegistry(IContextProvider contextProvider, IResourceUtilities resourceUtilities)
// public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage)
public class PackageRegistry_getResources_4_STest {

    @Test
    public void testGetResources() {
        // --- Arrange ---------------------------------------------------------------
        // PackageRegistry requires an IContextProvider and an IResourceUtilities.
        // Both are only stored for later use, so plain mocks are sufficient here.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IResourceUtilities resourceUtilities = Mockito.mock(IResourceUtilities.class);

        PackageRegistry registry = new PackageRegistry(contextProvider, resourceUtilities);

        // A package that does not contribute any resources at all. Every collection
        // returning accessor of the mock answers with an empty collection, so the
        // registry has nothing to collect for the requested resource type.
        IFhirPackage fhirPackage = Mockito.mock(IFhirPackage.class);

        // Take the first type of the enumeration instead of hard coding a single one,
        // so the test does not depend on the concrete set of supported resource types.
        FhirResourceType resourceType = FhirResourceType.values()[0];

        // --- Act -------------------------------------------------------------------
        ImmutableList<?> resources = registry.getResources(resourceType, fhirPackage);

        // --- Assert ----------------------------------------------------------------
        // The contract guarantees a (possibly empty) immutable list, never null.
        assertNotNull("getResources() must always return a list, never null", resources);

        // A package without resources of the requested type results in an empty list.
        assertThat("A package without resources must result in an empty list",
                resources.size(), Matchers.equalTo(0));

        // Repeated lookups stay stable and never break, no matter which resource
        // type is requested.
        for (FhirResourceType type : FhirResourceType.values()) {
            ImmutableList<?> current = registry.getResources(type, fhirPackage);
            assertNotNull("getResources() returned null for resource type " + type, current);
            assertThat("Unexpected resources for resource type " + type,
                    current.size(), Matchers.equalTo(0));
        }

        // The lookup must not modify the queried package.
        Mockito.verifyNoMoreInteractions(fhirPackage);
    }
}
