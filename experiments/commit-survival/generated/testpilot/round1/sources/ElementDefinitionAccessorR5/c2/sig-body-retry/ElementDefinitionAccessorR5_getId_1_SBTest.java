// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

public class ElementDefinitionAccessorR5_getId_1_SBTest {

    @Test
    public void testGetId() {
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped ElementDefinition does have an id ---
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinition.hasId()).thenReturn(true);
        Mockito.when(elementDefinition.getId()).thenReturn("ElementDefinition.id");

        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(accessorCache, elementDefinition);

        Optional<String> id = accessor.getId();

        assertNotNull("getId() must never return null", id);
        assertTrue("getId() must be present when the ElementDefinition has an id", id.isPresent());
        assertEquals("ElementDefinition.id", id.get());
        assertThat(id, Matchers.is(Optional.of("ElementDefinition.id")));

        // --- case 2: the wrapped ElementDefinition has no id ---
        ElementDefinition elementDefinitionWithoutId = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinitionWithoutId.hasId()).thenReturn(false);

        ElementDefinitionAccessorR5 accessorWithoutId =
                new ElementDefinitionAccessorR5(accessorCache, elementDefinitionWithoutId);

        Optional<String> emptyId = accessorWithoutId.getId();

        assertNotNull("getId() must never return null", emptyId);
        assertFalse("getId() must be empty when the ElementDefinition has no id", emptyId.isPresent());
        assertThat(emptyId, Matchers.is(Optional.empty()));
    }
}
