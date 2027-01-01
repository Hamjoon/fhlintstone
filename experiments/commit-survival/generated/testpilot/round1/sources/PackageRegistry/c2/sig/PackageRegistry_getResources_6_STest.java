// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.net.URI;
import java.util.List;

import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.FhirResourceType;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.packages.PackageRegistry
// public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI)
public class PackageRegistry_getResources_6_STest {

    @Test
    public void testGetResources() {
        // Collaborators of the registry are replaced by mocks so that the registry
        // can be tested in isolation (no real packages/context are loaded).
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IResourceUtilities resourceUtilities = Mockito.mock(IResourceUtilities.class);

        PackageRegistry packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);

        // The concrete resource type is irrelevant here - the registry has not been
        // populated with any package yet, therefore every lookup has to stay empty.
        FhirResourceType resourceType = FhirResourceType.values()[0];
        URI resourceUri = URI.create("Patient/example");

        List<?> resources = packageRegistry.getResources(resourceType, resourceUri);

        // The lookup must never return null, it always delivers an (immutable) list...
        assertThat(resources, Matchers.notNullValue());
        // ... and since no resources are known, that list has to be empty.
        assertEquals(0, resources.size());
    }
}
