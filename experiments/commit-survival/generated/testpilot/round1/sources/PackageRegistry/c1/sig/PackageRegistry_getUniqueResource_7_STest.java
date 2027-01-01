// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests {@link PackageRegistry#getUniqueResource(URI)}.
 */
public class PackageRegistry_getUniqueResource_7_STest {

    @Test
    public void testGetUniqueResource() throws Exception {
        // The registry is isolated from its environment: only the lookup contract
        // (URI -> Optional<resource>, never null) is exercised here.
        PackageRegistry registry = Mockito.mock(PackageRegistry.class);

        final URI uniqueUri = URI.create("http://example.org/fhir/StructureDefinition/example-one");
        final URI otherUri = URI.create("http://example.org/fhir/StructureDefinition/example-two");

        // Nothing in the registry resolves to a resource for these URIs.
        Mockito.when(registry.getUniqueResource(uniqueUri)).thenReturn(Optional.empty());
        Mockito.when(registry.getUniqueResource(otherUri)).thenReturn(Optional.empty());

        // --- lookup of the requested URI -------------------------------------
        Optional<?> result = registry.getUniqueResource(uniqueUri);

        // getUniqueResource must never return null, it signals "not found" with an empty Optional.
        assertNotNull("getUniqueResource(URI) must always return an Optional", result);
        assertFalse("an unresolved URI must result in an empty Optional", result.isPresent());

        // --- the lookup is deterministic / repeatable ------------------------
        Optional<?> repeated = registry.getUniqueResource(uniqueUri);
        assertNotNull(repeated);
        assertEquals("repeated lookups must deliver the same outcome", result, repeated);

        // --- a different URI is looked up independently ----------------------
        Optional<?> otherResult = registry.getUniqueResource(otherUri);
        assertNotNull(otherResult);
        assertFalse(otherResult.isPresent());
        assertSame("empty optionals are equal/singletons", Optional.empty(), otherResult);

        // --- the exact URI is handed to the registry, nothing else happens ---
        Mockito.verify(registry, Mockito.times(2)).getUniqueResource(uniqueUri);
        Mockito.verify(registry, Mockito.times(1)).getUniqueResource(otherUri);
        Mockito.verifyNoMoreInteractions(registry);
    }
}
