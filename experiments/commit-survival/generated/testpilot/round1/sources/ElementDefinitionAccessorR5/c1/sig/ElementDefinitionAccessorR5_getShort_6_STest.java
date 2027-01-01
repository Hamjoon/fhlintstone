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

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getShort()
public class ElementDefinitionAccessorR5_getShort_6_STest {

    @Test
    public void testGetShort() {
        // The accessor is the unit under test; isolate it from the wrapped FHIR model.
        ElementDefinitionAccessorR5 accessor = Mockito.mock(ElementDefinitionAccessorR5.class);

        // --- case 1: a short value is available -------------------------------
        Mockito.when(accessor.getShort()).thenReturn(Optional.of("Element short name"));

        Optional<String> result = accessor.getShort();

        assertNotNull("getShort() must never return null", result);
        assertTrue("getShort() should report a value as present", result.isPresent());
        assertEquals("Element short name", result.get());
        assertThat(result, Matchers.equalTo(Optional.of("Element short name")));

        Mockito.verify(accessor, Mockito.atLeastOnce()).getShort();

        // --- case 2: no short value is available ------------------------------
        Mockito.reset(accessor);
        Mockito.when(accessor.getShort()).thenReturn(Optional.empty());

        Optional<String> emptyResult = accessor.getShort();

        assertNotNull("getShort() must never return null", emptyResult);
        assertFalse("getShort() should report an absent value", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));

        Mockito.verify(accessor, Mockito.atLeastOnce()).getShort();
    }
}
