// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getName()
public class StructureDefinitionAccessorR4B_getName_1_STest {

    @Test
    public void testGetName() {
        // Cache dependency is not relevant for reading the plain "name" property,
        // so a simple mock is sufficient here.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- Case 1: a name is set -------------------------------------------------
        org.hl7.fhir.r4b.model.StructureDefinition namedResource =
                new org.hl7.fhir.r4b.model.StructureDefinition();
        namedResource.setName("MyStructureDefinition");

        // The accessor takes the cache first and the resource second.
        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(cache, namedResource);

        Optional<String> result = accessor.getName();

        assertNotNull("getName() must never return null", result);
        assertTrue("getName() must be present when a name exists", result.isPresent());
        assertEquals("MyStructureDefinition", result.get());
        assertThat(result, Matchers.<Optional<String>>equalTo(Optional.of("MyStructureDefinition")));

        // Repeated calls must deliver the same value (no side effects / caching issues).
        assertThat(accessor.getName(), Matchers.<Optional<String>>equalTo(Optional.of("MyStructureDefinition")));

        // --- Case 2: no name is set ------------------------------------------------
        org.hl7.fhir.r4b.model.StructureDefinition unnamedResource =
                new org.hl7.fhir.r4b.model.StructureDefinition();

        StructureDefinitionAccessorR4B emptyAccessor =
                new StructureDefinitionAccessorR4B(cache, unnamedResource);

        Optional<String> emptyResult = emptyAccessor.getName();

        assertNotNull("getName() must never return null", emptyResult);
        assertFalse("getName() must be empty when no name exists", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.<Optional<String>>equalTo(Optional.<String>empty()));
    }
}
