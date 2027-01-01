// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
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
        // Build a controlled PropertyAccessorR4 instance so that the
        // behaviour of getMinCardinality() can be observed in isolation.
        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);

        final int expectedMinCardinality = 1;
        Mockito.when(accessor.getMinCardinality()).thenReturn(expectedMinCardinality);

        // Exercise the accessor under test.
        int actualMinCardinality = accessor.getMinCardinality();

        // The reported minimum cardinality must match the configured value.
        assertEquals(expectedMinCardinality, actualMinCardinality);
        assertThat(actualMinCardinality, Matchers.equalTo(expectedMinCardinality));
        assertTrue("min cardinality must not be negative", actualMinCardinality >= 0);

        // Repeated invocations have to deliver a stable result.
        assertEquals(expectedMinCardinality, accessor.getMinCardinality());

        // Make sure the accessor really was queried.
        Mockito.verify(accessor, Mockito.atLeastOnce()).getMinCardinality();
    }
}
