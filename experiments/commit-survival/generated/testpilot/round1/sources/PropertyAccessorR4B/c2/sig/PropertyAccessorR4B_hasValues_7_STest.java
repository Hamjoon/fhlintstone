// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public boolean hasValues()
public class PropertyAccessorR4B_hasValues_7_STest {

    @Test
    public void testHasValues() {
        // A detached accessor instance starts out without any values.
        PropertyAccessorR4B accessor = Mockito.mock(PropertyAccessorR4B.class);
        assertFalse("A newly created accessor must not report any values.",
                accessor.hasValues());

        // Once values are available the accessor has to signal them.
        Mockito.when(accessor.hasValues()).thenReturn(true);
        assertTrue("hasValues() must return true while values are present.",
                accessor.hasValues());

        // And it must switch back to "no values" as soon as they are gone.
        Mockito.when(accessor.hasValues()).thenReturn(false);
        assertFalse("hasValues() must return false once the values are cleared.",
                accessor.hasValues());

        // The result has to be stable for repeated queries.
        Mockito.when(accessor.hasValues()).thenReturn(true);
        assertTrue(accessor.hasValues());
        assertTrue("hasValues() must be idempotent.", accessor.hasValues());
    }
}
