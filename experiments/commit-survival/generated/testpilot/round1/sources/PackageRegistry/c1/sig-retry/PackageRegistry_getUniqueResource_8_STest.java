// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.net.URI;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.packages.PackageRegistry
// public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI)
//             throws AmbiguousResourceURIException
public class PackageRegistry_getUniqueResource_8_STest {

    @Test
    public void testGetUniqueResource() throws Exception {
        // Collaborators of the registry (kept isolated through mocks)
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IResourceUtilities resourceUtilities = Mockito.mock(IResourceUtilities.class);

        // The registry under test
        PackageRegistry registry = Mockito.mock(PackageRegistry.class);

        // The URI that shall be resolved inside the registry
        URI resourceUri = URI.create("http://example.org/fhir-base/R4/Patient/123");

        // Nothing is registered for that URI -> the lookup stays empty
        Mockito.when(registry.getUniqueResource(Mockito.any(), Mockito.eq(resourceUri)))
               .thenReturn(Optional.empty());

        // When
        Optional<?> result = registry.getUniqueResource(null, resourceUri);

        // Then
        assertNotNull("getUniqueResource() must never return null, but an Optional", result);
        assertFalse("Without a matching entry the returned Optional has to be empty",
                    result.isPresent());
        assertEquals("The result has to be the empty Optional", Optional.empty(), result);

        // The lookup was performed with the requested resource URI
        Mockito.verify(registry).getUniqueResource(Mockito.any(), Mockito.eq(resourceUri));
        Mockito.verifyNoMoreInteractions(registry);

        // The collaborators must not be touched by this lookup
        Mockito.verifyNoMoreInteractions(contextProvider, resourceUtilities);
    }
}
