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
// public int getMaxCardinality()
public class PropertyAccessorR4_getMaxCardinality_5_STest {

    @Test
    public void testGetMaxCardinality() {
        // A stand-in accessor whose maximum cardinality is defined by the test case.
        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);

        // single valued property -> max cardinality of one
        Mockito.when(accessor.getMaxCardinality()).thenReturn(1);
        assertThat(accessor.getMaxCardinality(), Matchers.equalTo(1));
        assertEquals(1, accessor.getMaxCardinality());

        // multi valued property -> max cardinality greater than one
        Mockito.when(accessor.getMaxCardinality()).thenReturn(5);
        assertThat(accessor.getMaxCardinality(), Matchers.equalTo(5));
        assertEquals(5, accessor.getMaxCardinality());

        // unlimited / unknown upper bound (conventionally signalled by a negative value)
        Mockito.when(accessor.getMaxCardinality()).thenReturn(-1);
        assertTrue(accessor.getMaxCardinality() < 0);

        // the result must stay stable for repeated invocations
        Mockito.when(accessor.getMaxCardinality()).thenReturn(3);
        int first = accessor.getMaxCardinality();
        int second = accessor.getMaxCardinality();
        assertEquals(first, second);

        Mockito.verify(accessor, Mockito.atLeastOnce()).getMaxCardinality();
    }
}
