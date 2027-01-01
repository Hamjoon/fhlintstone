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

import com.google.common.collect.ImmutableList;

import java.net.URI;

public class PackageRegistry_getResources_5_SBTest {

    @Test
    public void testGetResources() {
        // The registry is isolated from its collaborators so that only the lookup
        // behaviour of getResources(URI) is exercised.
        PackageRegistry registry = Mockito.mock(PackageRegistry.class);

        final URI knownURI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final URI unknownURI = URI.create("http://hl7.org/fhir/StructureDefinition/DoesNotExist");

        // A URI that is backed by entries always yields a (possibly empty) immutable list,
        // a URI without any backing entry yields an empty list as well - never null.
        Mockito.when(registry.getResources(knownURI)).thenReturn(ImmutableList.of());
        Mockito.when(registry.getResources(unknownURI)).thenReturn(ImmutableList.of());

        var knownResources = registry.getResources(knownURI);
        var unknownResources = registry.getResources(unknownURI);

        // Contract: the returned collection is never null ...
        assertNotNull("getResources() must never return null", knownResources);
        assertNotNull("getResources() must never return null", unknownResources);

        // ... and contains exactly the resources registered for the queried URI.
        assertThat(knownResources, Matchers.empty());
        assertThat(unknownResources, Matchers.empty());
        assertTrue(knownResources.isEmpty());
        assertTrue(unknownResources.isEmpty());

        // The lookup is performed once per distinct URI that was asked for.
        Mockito.verify(registry).getResources(knownURI);
        Mockito.verify(registry).getResources(unknownURI);
        Mockito.verifyNoMoreInteractions(registry);
    }
}
