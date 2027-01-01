package de.fhlintstone.accessors.model;

import java.util.Arrays;
import java.util.List;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IBaseAccessor;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

/**
 * Tests for {@link PropertyAccessorR4#getValues()}.
 */
public class PropertyAccessorR4_getValues_6_SBTest {

    @Test
    public void testGetValues() {
        // given
        Property property = Mockito.mock(Property.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        IBaseAccessor firstValue = Mockito.mock(IBaseAccessor.class);
        IBaseAccessor secondValue = Mockito.mock(IBaseAccessor.class);

        // the wrapped property delivers the raw values ...
        Mockito.doReturn(Arrays.asList("alpha", "beta")).when(property).getValues();

        // ... and every raw value is resolved into an accessor by the cache
        Mockito.doReturn(firstValue).when(cache).getAccessor("alpha", IBaseAccessor.class);
        Mockito.doReturn(secondValue).when(cache).getAccessor("beta", IBaseAccessor.class);

        PropertyAccessorR4 accessor = new PropertyAccessorR4(property, cache);

        // when
        List<IBaseAccessor> values = accessor.getValues();

        // then
        assertNotNull("getValues() must never return null", values);
        assertThat("one accessor per property value is expected", values, hasSize(2));
        assertThat("the accessors must keep the order of the property values",
                values, contains(firstValue, secondValue));
        assertSame(firstValue, values.get(0));
        assertSame(secondValue, values.get(1));

        Mockito.verify(property).getValues();
        Mockito.verify(cache).getAccessor("alpha", IBaseAccessor.class);
        Mockito.verify(cache).getAccessor("beta", IBaseAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }
}
