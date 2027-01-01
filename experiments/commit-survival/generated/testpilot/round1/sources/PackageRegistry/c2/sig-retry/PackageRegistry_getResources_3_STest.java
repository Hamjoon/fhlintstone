// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.process.IContextProvider;
import de.fhlintstone.fhir.IResourceUtilities;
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
        // collaborators of the registry are not needed for this code path,
        // therefore plain mocks are sufficient here
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IResourceUtilities resourceUtilities = Mockito.mock(IResourceUtilities.class);

        PackageRegistry packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);

        // a package without any resources must not fail, it simply yields no resources
        IFhirPackage emptyPackage = Mockito.mock(IFhirPackage.class);

        // getResources() returns an ImmutableList<IBaseResource>; the concrete generic type names
        // are not needed for the assertions below, so the result is used directly (no extra imports)

        // the contract of getResources() is to never return null ...
        assertThat("getResources() must never return null",
                packageRegistry.getResources(emptyPackage),
                Matchers.notNullValue());

        // ... and to return an (immutable) list that contains nothing for an empty package
        assertThat("an empty package must not produce any resources",
                packageRegistry.getResources(emptyPackage),
                Matchers.empty());

        // the registry must not touch the package collaborators while resolving an empty package
        Mockito.verifyNoInteractions(resourceUtilities);
    }
}
