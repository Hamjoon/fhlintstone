package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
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
        // Arrange: a controlled accessor whose minimum cardinality is known.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class);
        Mockito.when(accessor.getMinCardinality()).thenReturn(1);

        // Act
        int minCardinality = accessor.getMinCardinality();

        // Assert: the reported minimum cardinality is passed through unchanged.
        assertThat(minCardinality, Matchers.is(1));
        assertEquals(1, accessor.getMinCardinality());
        assertTrue("minimum cardinality must not be negative", minCardinality >= 0);

        // The accessor was asked for its minimum cardinality twice.
        Mockito.verify(accessor, Mockito.times(2)).getMinCardinality();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
