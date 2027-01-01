package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

public class PropertyAccessorR5_getValues_6_SBTest {

    @Test
    public void testGetValues() {
        // Mock the underlying property and the accessor cache.
        Property property = Mockito.mock(Property.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // The property exposes two distinct values.
        Object value1 = new Object();
        Object value2 = new Object();
        Mockito.doReturn(Arrays.asList(value1, value2)).when(property).getValues();

        // The cache maps each value to a dedicated IBaseAccessor.
        IBaseAccessor accessor1 = Mockito.mock(IBaseAccessor.class);
        IBaseAccessor accessor2 = Mockito.mock(IBaseAccessor.class);
        Mockito.doReturn(accessor1).when(cache).getAccessor(value1, IBaseAccessor.class);
        Mockito.doReturn(accessor2).when(cache).getAccessor(value2, IBaseAccessor.class);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(property, cache);

        List<IBaseAccessor> result = accessor.getValues();

        // Each property value is mapped (in order) to its cached accessor.
        assertThat(result, Matchers.contains(accessor1, accessor2));

        // The cache is consulted once per property value.
        Mockito.verify(cache).getAccessor(value1, IBaseAccessor.class);
        Mockito.verify(cache).getAccessor(value2, IBaseAccessor.class);
    }
}
