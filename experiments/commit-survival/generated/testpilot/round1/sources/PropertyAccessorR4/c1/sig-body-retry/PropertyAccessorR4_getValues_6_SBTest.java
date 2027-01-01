package de.fhlintstone.accessors.model;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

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
        final Property property = Mockito.mock(Property.class);
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // the accessors created by the cache - keyed by the raw property value
        final Map<String, Object> resolvedAccessors = new LinkedHashMap<String, Object>();

        // the wrapped property delivers the raw values ...
        Mockito.doReturn(Arrays.asList("alpha", "beta")).when(property).getValues();

        // ... and every raw value is resolved into an accessor by the cache.
        // The concrete accessor type is taken from the class token used by the
        // implementation, so the test does not depend on that exact type.
        Mockito.doAnswer(new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                String key = String.valueOf(invocation.getArguments()[0]);
                Class<?> type = (Class<?>) invocation.getArguments()[1];
                Object accessor = Mockito.mock(type);
                resolvedAccessors.put(key, accessor);
                return accessor;
            }
        }).when(cache).getAccessor(Mockito.anyString(), Mockito.any());

        PropertyAccessorR4 accessor = new PropertyAccessorR4(property, cache);

        // when
        List<?> result = accessor.getValues();

        // then
        assertNotNull("getValues() must never return null", result);

        @SuppressWarnings("unchecked")
        List<Object> values = (List<Object>) result;

        assertThat("one accessor per property value is expected", values, hasSize(2));
        assertThat("the accessors must keep the order of the property values",
                values, contains(resolvedAccessors.get("alpha"), resolvedAccessors.get("beta")));
        assertSame("the first property value must be mapped to the first accessor",
                resolvedAccessors.get("alpha"), values.get(0));
        assertSame("the second property value must be mapped to the second accessor",
                resolvedAccessors.get("beta"), values.get(1));

        Mockito.verify(property).getValues();
        Mockito.verify(cache).getAccessor(Mockito.eq("alpha"), Mockito.any());
        Mockito.verify(cache).getAccessor(Mockito.eq("beta"), Mockito.any());
    }
}
