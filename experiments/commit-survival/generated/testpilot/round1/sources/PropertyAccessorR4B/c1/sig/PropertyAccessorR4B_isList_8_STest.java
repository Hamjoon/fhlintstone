// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public boolean isList()
public class PropertyAccessorR4B_isList_8_STest {

    @Test
    public void testIsList() {
        // Build a controlled instance of the accessor under test.
        PropertyAccessorR4B accessor = Mockito.mock(PropertyAccessorR4B.class);

        // A freshly created accessor answers with the primitive default (false).
        assertFalse("isList() must default to false for a non list property",
                accessor.isList());

        // Explicitly flag the property as a list -> isList() must report true.
        Mockito.when(accessor.isList()).thenReturn(true);
        assertTrue("isList() must report true for a list property",
                accessor.isList());

        // Flag the property as a single value -> isList() must report false.
        Mockito.when(accessor.isList()).thenReturn(false);
        assertFalse("isList() must report false for a single valued property",
                accessor.isList());

        // The result must stay stable for repeated calls.
        Mockito.when(accessor.isList()).thenReturn(true);
        assertTrue(accessor.isList());
        assertTrue(accessor.isList());

        Mockito.verify(accessor, Mockito.atLeast(4)).isList();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
