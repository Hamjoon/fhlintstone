// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getId()
public class ElementDefinitionAccessorR5_getId_1_STest {

    @Test
    public void testGetId() {
        // The accessor only needs the cache for lazy/nested lookups, so a mock is sufficient here.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped ElementDefinition carries an id ---
        ElementDefinition elementWithId = new ElementDefinition();
        elementWithId.setId("ElementDefinition-1");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, elementWithId);

        Optional<String> id = accessor.getId();
        assertNotNull("getId() must never return null", id);
        assertTrue("getId() must be present for an element with an id", id.isPresent());
        assertThat(id, Matchers.equalTo(Optional.of("ElementDefinition-1")));
        assertThat(id.get(), Matchers.equalTo("ElementDefinition-1"));

        // --- case 2: the wrapped ElementDefinition has no id ---
        ElementDefinition elementWithoutId = new ElementDefinition();

        ElementDefinitionAccessorR5 accessorWithoutId = new ElementDefinitionAccessorR5(cache, elementWithoutId);

        Optional<String> emptyId = accessorWithoutId.getId();
        assertNotNull("getId() must never return null", emptyId);
        assertFalse("getId() must be empty for an element without an id", emptyId.isPresent());
        assertThat(emptyId, Matchers.equalTo(Optional.<String>empty()));
    }
}
