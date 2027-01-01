// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR4B_getShort_6_SBTest {

    @Test
    public void testGetShort() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Case 1: the wrapped ElementDefinition carries a "short" value
        ElementDefinition elementDefinitionWithShort = new ElementDefinition();
        elementDefinitionWithShort.setShort("the short name");

        ElementDefinitionAccessorR4B accessorWithShort =
                new ElementDefinitionAccessorR4B(elementDefinitionWithShort, cache);

        Optional<String> shortValue = accessorWithShort.getShort();

        assertNotNull("getShort() must never return null", shortValue);
        assertTrue("getShort() must return a value when 'short' is set", shortValue.isPresent());
        assertEquals("the short name", shortValue.get());

        // Case 2: the wrapped ElementDefinition has no "short" value
        ElementDefinition elementDefinitionWithoutShort = new ElementDefinition();

        ElementDefinitionAccessorR4B accessorWithoutShort =
                new ElementDefinitionAccessorR4B(elementDefinitionWithoutShort, cache);

        Optional<String> emptyShortValue = accessorWithoutShort.getShort();

        assertNotNull("getShort() must never return null", emptyShortValue);
        assertFalse("getShort() must be empty when 'short' is not set", emptyShortValue.isPresent());
        assertEquals(Optional.empty(), emptyShortValue);
    }
}
