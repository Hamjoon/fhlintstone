// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.IAccessorCache;
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import org.hl7.fhir.r4.model.Property;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public int getMaxCardinality()
// @Override
//     public int getMaxCardinality() {
//         return this.property.getMaxCardinality();
//     }
public class PropertyAccessorR4_getMaxCardinality_5_SBTest {

    @Test
    public void testGetMaxCardinality() {
        // given: a mocked underlying FHIR property that reports a fixed maximum cardinality
        final int expectedMaxCardinality = 3;
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.getMaxCardinality()).thenReturn(expectedMaxCardinality);

        // the accessor requires an accessor cache in addition to the wrapped property
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // when: the accessor is created and its maximum cardinality is requested
        PropertyAccessorR4 accessor = new PropertyAccessorR4(accessorCache, property);
        int actualMaxCardinality = accessor.getMaxCardinality();

        // then: the value of the wrapped property is returned unchanged
        assertEquals(expectedMaxCardinality, actualMaxCardinality);

        // and: the accessor really delegates to the wrapped property
        Mockito.verify(property).getMaxCardinality();
    }
}
