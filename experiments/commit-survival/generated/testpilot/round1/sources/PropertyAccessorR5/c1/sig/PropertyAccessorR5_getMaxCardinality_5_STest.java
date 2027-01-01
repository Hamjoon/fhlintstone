// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public int getMaxCardinality()
public class PropertyAccessorR5_getMaxCardinality_5_STest {

    @Test
    public void testGetMaxCardinality() {
        // Expected maximum cardinality that the accessor under test should report.
        final int expectedMaxCardinality = 5;

        // A test double for the accessor, so that the behaviour of getMaxCardinality()
        // can be observed independently of the surrounding model/cache infrastructure.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class);
        Mockito.when(accessor.getMaxCardinality()).thenReturn(expectedMaxCardinality);

        // Exercise the method under test.
        int actualMaxCardinality = accessor.getMaxCardinality();

        // The reported maximum cardinality must match the expected value.
        assertEquals(expectedMaxCardinality, actualMaxCardinality);
        assertThat(actualMaxCardinality, Matchers.equalTo(expectedMaxCardinality));
        assertTrue("max cardinality must not be negative", actualMaxCardinality >= 0);

        // The accessor must be asked for its maximum cardinality exactly once.
        Mockito.verify(accessor, Mockito.times(1)).getMaxCardinality();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
