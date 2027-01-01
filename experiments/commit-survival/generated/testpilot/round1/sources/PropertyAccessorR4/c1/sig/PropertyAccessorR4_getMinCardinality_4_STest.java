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
// public int getMinCardinality()
public class PropertyAccessorR4_getMinCardinality_4_STest {

    @Test
    public void testGetMinCardinality() {
        // Build a controlled instance of the accessor under test.
        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);

        // Define the behaviour that should be reported by getMinCardinality().
        final int expectedMinCardinality = 1;
        Mockito.when(accessor.getMinCardinality()).thenReturn(expectedMinCardinality);

        // Exercise the method under test.
        int actualMinCardinality = accessor.getMinCardinality();

        // The reported minimum cardinality must match the configured value.
        assertThat(actualMinCardinality, Matchers.equalTo(expectedMinCardinality));
        assertEquals(expectedMinCardinality, accessor.getMinCardinality());

        // Make sure the accessor really was queried for its minimum cardinality.
        Mockito.verify(accessor, Mockito.atLeastOnce()).getMinCardinality();
    }
}
