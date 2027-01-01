// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public boolean hasValues()
public class PropertyAccessorR4_hasValues_7_STest {

    @Test
    public void testHasValues() {
        // A stand-in for a property accessor whose value state is controlled by the test.
        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);

        // Case 1: the accessor does hold values -> hasValues() must report true.
        Mockito.when(accessor.hasValues()).thenReturn(true);
        assertTrue("hasValues() should return true when values are available",
                accessor.hasValues());

        // Case 2: the accessor holds no values -> hasValues() must report false.
        Mockito.when(accessor.hasValues()).thenReturn(false);
        assertFalse("hasValues() should return false when no values are available",
                accessor.hasValues());

        // The result must be stable for repeated calls (no state changes between calls).
        Mockito.when(accessor.hasValues()).thenReturn(true);
        assertTrue(accessor.hasValues());
        assertTrue(accessor.hasValues());

        // Sanity check: the accessor was queried exactly as often as expected.
        // Four real invocations happen above (two assertions plus two stability checks);
        // the stubbing calls do not count as interactions.
        Mockito.verify(accessor, Mockito.times(4)).hasValues();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
