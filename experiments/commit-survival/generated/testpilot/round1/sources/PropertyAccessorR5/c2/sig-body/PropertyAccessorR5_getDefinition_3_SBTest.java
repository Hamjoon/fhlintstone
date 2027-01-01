package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyAccessorR5_getDefinition_3_SBTest {

    @Test
    public void testGetDefinition() {
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.getDefinition()).thenReturn("the property definition");

        PropertyAccessorR5 accessor = new PropertyAccessorR5(property);

        assertThat(accessor.getDefinition(), Matchers.is("the property definition"));
    }
}
