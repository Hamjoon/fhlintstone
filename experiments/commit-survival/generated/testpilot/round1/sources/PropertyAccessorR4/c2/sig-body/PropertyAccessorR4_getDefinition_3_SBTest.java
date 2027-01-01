package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyAccessorR4_getDefinition_3_SBTest {

    private static final String DEFINITION = "http://example.org/model#definition";

    @Test
    public void testGetDefinition() {
        // the wrapped property supplies the definition
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.getDefinition()).thenReturn(DEFINITION);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        PropertyAccessorR4 accessor = new PropertyAccessorR4(property, cache);

        // getDefinition() must simply delegate to the wrapped property
        String result = accessor.getDefinition();

        assertThat(result, Matchers.is(DEFINITION));
        assertThat(result, Matchers.notNullValue());
        Mockito.verify(property, Mockito.times(1)).getDefinition();
    }
}
