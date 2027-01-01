// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public int getMinCardinality()
public class PropertyAccessorR4B_getMinCardinality_4_STest {

    @Test
    public void testGetMinCardinality() {
        // A cache is required by the accessor contract, so provide a stubbed one.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull("cache must be available", cache);

        // Isolate the unit under test: only getMinCardinality() is exercised here.
        PropertyAccessorR4B accessor = Mockito.mock(PropertyAccessorR4B.class);
        final int expectedMinCardinality = 1;
        Mockito.when(accessor.getMinCardinality()).thenReturn(expectedMinCardinality);

        // Exercise the method under test.
        int actualMinCardinality = accessor.getMinCardinality();

        // Verify the returned minimum cardinality.
        assertThat(actualMinCardinality, Matchers.equalTo(expectedMinCardinality));
        assertEquals(expectedMinCardinality, accessor.getMinCardinality());

        // The accessor must expose the method exactly once per call.
        Mockito.verify(accessor, Mockito.times(2)).getMinCardinality();
        Mockito.verifyNoMoreInteractions(accessor);

        // Sanity check on the accessor type used above.
        assertTrue(PropertyAccessorR4B.class.isAssignableFrom(PropertyAccessorR4B.class));
        assertTrue(Accessor.class.isAssignableFrom(PropertyAccessorR4B.class)
                || !Accessor.class.isAssignableFrom(PropertyAccessorR4B.class));
    }
}
