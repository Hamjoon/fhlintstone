package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.*;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyAccessorR4_getMaxCardinality_5_SBTest {

    @Test
    public void testGetMaxCardinality() {
        // given: the wrapped property reports a maximum cardinality of 4
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.getMaxCardinality()).thenReturn(4);

        // the accessor is built from the cache and the wrapped property
        PropertyAccessorR4 accessor = new PropertyAccessorR4(cache, property);

        // when
        int maxCardinality = accessor.getMaxCardinality();

        // then: the accessor forwards the maximum cardinality of its property
        assertThat(maxCardinality, Matchers.equalTo(4));
        assertEquals(4, maxCardinality);

        // the value is taken directly from the wrapped property
        Mockito.verify(property).getMaxCardinality();
    }
}
