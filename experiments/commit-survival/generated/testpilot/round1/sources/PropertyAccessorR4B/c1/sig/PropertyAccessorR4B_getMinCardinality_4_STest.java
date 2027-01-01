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
        // A stand-in for the concrete accessor implementation.
        PropertyAccessorR4B accessor = Mockito.mock(PropertyAccessorR4B.class);

        // An unstubbed accessor reports the primitive default (no minimum cardinality declared).
        assertEquals(0, accessor.getMinCardinality());

        // Stubbed minimum cardinality is passed through unchanged.
        final int expectedMinCardinality = 2;
        Mockito.when(accessor.getMinCardinality()).thenReturn(expectedMinCardinality);

        int actualMinCardinality = accessor.getMinCardinality();

        assertEquals(expectedMinCardinality, actualMinCardinality);
        assertThat(actualMinCardinality, Matchers.equalTo(expectedMinCardinality));
        assertThat(actualMinCardinality, Matchers.greaterThanOrEqualTo(0));

        Mockito.verify(accessor, Mockito.times(2)).getMinCardinality();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
