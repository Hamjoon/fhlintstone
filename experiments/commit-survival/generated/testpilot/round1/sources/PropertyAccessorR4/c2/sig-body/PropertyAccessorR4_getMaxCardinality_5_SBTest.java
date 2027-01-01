// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyAccessorR4_getMaxCardinality_5_SBTest {

    @Test
    public void testGetMaxCardinality() {
        // given: the wrapped property reports a maximum cardinality of 4
        Accessor property = Mockito.mock(Accessor.class);
        Mockito.when(property.getMaxCardinality()).thenReturn(4);

        PropertyAccessorR4 accessor = new PropertyAccessorR4(property);

        // when / then: the accessor forwards the maximum cardinality of its property
        assertThat(accessor.getMaxCardinality(), Matchers.equalTo(4));
        assertEquals(4, accessor.getMaxCardinality());

        // the value is taken directly from the wrapped property
        Mockito.verify(property).getMaxCardinality();
    }
}
