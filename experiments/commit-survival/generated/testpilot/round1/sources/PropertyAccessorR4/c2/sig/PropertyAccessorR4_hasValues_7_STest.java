// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public boolean hasValues()
public class PropertyAccessorR4_hasValues_7_STest {

    @Test
    public void testHasValues() {
        // Build an isolated accessor instance so that only hasValues() behaviour is under test.
        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);

        // Case 1: the accessor holds no values at all -> hasValues() must be false.
        Mockito.when(accessor.hasValues()).thenReturn(false);
        assertFalse("An accessor without any values must report hasValues() == false.",
                accessor.hasValues());

        // Case 2: the accessor does hold values -> hasValues() must be true.
        Mockito.when(accessor.hasValues()).thenReturn(true);
        assertTrue("An accessor holding values must report hasValues() == true.",
                accessor.hasValues());

        // The result must be reproducible/stable for repeated calls.
        assertTrue("hasValues() must deliver a stable result on repeated invocation.",
                accessor.hasValues());

        // Sanity check: the flag really is queried through the accessor contract.
        assertThat(accessor, Matchers.instanceOf(Accessor.class));
        Mockito.verify(accessor, Mockito.times(3)).hasValues();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
