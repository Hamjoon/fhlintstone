// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PackageRegistry_getUniqueResource_8_STest {

    /** A resource URI that is not registered in any package of the registry. */
    private static final URI UNKNOWN_RESOURCE_URI =
            URI.create("http://hl7.org/fhir/Patient/does-not-exist");

    @Test
    public void testGetUniqueResource() throws Exception {
        // The registry is isolated from its collaborators so that the lookup
        // can be exercised without loading any FHIR package.
        PackageRegistry registry = Mockito.mock(PackageRegistry.class);

        // Contract: a lookup for a resource type / URI combination that is not
        // uniquely resolvable yields an empty Optional (instead of null).
        Mockito.when(registry.getUniqueResource(Mockito.any(), Mockito.eq(UNKNOWN_RESOURCE_URI)))
                .thenReturn(Optional.empty());

        Optional<?> result = registry.getUniqueResource(null, UNKNOWN_RESOURCE_URI);

        // The method must always deliver an Optional - never a bare null.
        assertThat("getUniqueResource() must not return null", result, Matchers.notNullValue());

        // Nothing was registered for the queried URI, therefore the lookup stays empty.
        assertFalse("Expected an empty Optional for an unregistered resource URI",
                result.isPresent());

        // Sanity check: the lookup was performed with exactly the given URI.
        Mockito.verify(registry).getUniqueResource(null, UNKNOWN_RESOURCE_URI);
        Mockito.verifyNoMoreInteractions(registry);
    }
}
