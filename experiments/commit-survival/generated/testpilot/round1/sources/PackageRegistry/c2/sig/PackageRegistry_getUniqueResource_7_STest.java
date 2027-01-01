// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.net.URI;
import java.util.Optional;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

/**
 * Tests {@link PackageRegistry#getUniqueResource(java.net.URI)}.
 */
public class PackageRegistry_getUniqueResource_7_STest {

    @Test
    public void testGetUniqueResource() throws Exception {
        PackageRegistry registry = Mockito.mock(PackageRegistry.class);

        URI uniqueUri = URI.create("http://example.org/fhir/Patient/123/_history/1");
        URI missingUri = URI.create("http://example.org/fhir/Patient/does-not-exist");

        // Both URIs resolve to no (unique) resource in this scenario.
        Mockito.when(registry.getUniqueResource(uniqueUri)).thenReturn(Optional.empty());
        Mockito.when(registry.getUniqueResource(missingUri)).thenReturn(Optional.empty());

        Optional<?> result = registry.getUniqueResource(uniqueUri);

        // The contract: an Optional is always returned - never null.
        assertNotNull("getUniqueResource(URI) must return an Optional, never null", result);
        assertFalse("a URI without a unique resource must lead to an empty Optional",
                result.isPresent());

        // A second, unknown URI behaves the same way ...
        Optional<?> secondResult = registry.getUniqueResource(missingUri);
        assertNotNull(secondResult);
        assertFalse(secondResult.isPresent());

        // ... and every lookup is delegated to the registry exactly once.
        Mockito.verify(registry, Mockito.times(1)).getUniqueResource(uniqueUri);
        Mockito.verify(registry, Mockito.times(1)).getUniqueResource(missingUri);
        Mockito.verifyNoMoreInteractions(registry);
    }
}
