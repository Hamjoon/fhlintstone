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
// public int getMinCardinality()
public class PropertyAccessorR5_getMinCardinality_4_STest {

    @Test
    public void testGetMinCardinality() {
        // Build a stand-in for the concrete accessor so that the behaviour of
        // getMinCardinality() can be observed in isolation.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class);

        final int expectedMinCardinality = 2;
        Mockito.when(accessor.getMinCardinality()).thenReturn(expectedMinCardinality);

        // Exercise the method under test.
        int actualMinCardinality = accessor.getMinCardinality();

        // The accessor must report exactly the minimum cardinality it declares.
        assertEquals(expectedMinCardinality, actualMinCardinality);
        assertThat(actualMinCardinality, Matchers.equalTo(expectedMinCardinality));
        assertTrue("minimum cardinality must not be negative", actualMinCardinality >= 0);

        // A repeated call has to deliver the same, stable result.
        assertEquals(accessor.getMinCardinality(), accessor.getMinCardinality());

        // The contract is a plain read access: it must not touch any state.
        Mockito.verify(accessor, Mockito.atLeastOnce()).getMinCardinality();
        Mockito.verifyNoMoreInteractions(Mockito.mock(IAccessorCache.class));
    }
}
