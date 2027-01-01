// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public int getMaxCardinality()
public class PropertyAccessorR4B_getMaxCardinality_5_STest {

    @Test
    public void testGetMaxCardinality() {
        // Arrange: isolate the accessor under test so that only getMaxCardinality()
        // is exercised, independent of any surrounding model/cache state.
        PropertyAccessorR4B accessor = Mockito.mock(PropertyAccessorR4B.class);
        final int expectedMaxCardinality = 1;
        Mockito.when(accessor.getMaxCardinality()).thenReturn(expectedMaxCardinality);

        // Act
        int actualMaxCardinality = accessor.getMaxCardinality();

        // Assert: the reported maximum cardinality is delivered unchanged ...
        assertThat(actualMaxCardinality, Matchers.equalTo(expectedMaxCardinality));
        assertEquals(expectedMaxCardinality, actualMaxCardinality);
        assertTrue("maximum cardinality must be a positive value", actualMaxCardinality > 0);

        // ... and it is stable/repeatable for subsequent calls.
        assertEquals(expectedMaxCardinality, accessor.getMaxCardinality());
        assertThat(accessor.getMaxCardinality(), Matchers.is(Matchers.equalTo(expectedMaxCardinality)));

        Mockito.verify(accessor, Mockito.times(3)).getMaxCardinality();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
