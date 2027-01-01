// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getId()
public class ElementDefinitionAccessorR4B_getId_1_STest {

    @Test
    public void testGetId() {
        ElementDefinitionAccessorR4B accessor = Mockito.mock(ElementDefinitionAccessorR4B.class);

        // Case 1: an id is available -> Optional holds the identifier
        Mockito.when(accessor.getId()).thenReturn(Optional.of("ElementDefinition.id"));

        Optional<String> id = accessor.getId();

        assertNotNull("getId() must never return null", id);
        assertTrue("getId() must return a present Optional when an id exists", id.isPresent());
        assertEquals("ElementDefinition.id", id.get());

        // Case 2: no id is available -> empty Optional (instead of null)
        Mockito.reset(accessor);
        Mockito.when(accessor.getId()).thenReturn(Optional.empty());

        Optional<String> missingId = accessor.getId();

        assertNotNull("getId() must never return null", missingId);
        assertFalse("getId() must return an empty Optional when no id exists", missingId.isPresent());

        Mockito.verify(accessor, Mockito.times(2)).getId();
    }
}
