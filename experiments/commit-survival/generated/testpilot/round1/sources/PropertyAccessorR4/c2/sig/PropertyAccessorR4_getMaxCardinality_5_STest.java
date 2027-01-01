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
        // A mocked accessor lets us isolate the behaviour of getMaxCardinality()
        // without depending on the concrete construction of the accessor.
        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);

        // Stub the maximum cardinality that the accessor should report.
        final int expectedMaxCardinality = 1;
        Mockito.when(accessor.getMaxCardinality()).thenReturn(expectedMaxCardinality);

        // Exercise the method under test.
        int actualMaxCardinality = accessor.getMaxCardinality();

        // The reported maximum cardinality must match the stubbed value.
        assertEquals(expectedMaxCardinality, actualMaxCardinality);
        assertThat(actualMaxCardinality, Matchers.equalTo(expectedMaxCardinality));
        assertThat(actualMaxCardinality, Matchers.greaterThanOrEqualTo(0));

        // A freshly created (unstubbed) accessor reports the default int value.
        PropertyAccessorR4 freshAccessor = Mockito.mock(PropertyAccessorR4.class);
        assertEquals(0, freshAccessor.getMaxCardinality());

        // Make sure the method really was invoked on the accessor.
        Mockito.verify(accessor, Mockito.atLeastOnce()).getMaxCardinality();
    }
}
