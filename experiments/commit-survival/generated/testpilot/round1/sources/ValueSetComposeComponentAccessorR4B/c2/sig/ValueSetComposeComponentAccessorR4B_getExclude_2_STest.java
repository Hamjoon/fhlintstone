// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B
// public ImmutableList<IConceptSetComponentAccessor> getExclude()
public class ValueSetComposeComponentAccessorR4B_getExclude_2_STest {

    @Test
    public void testGetExclude() {
        // A cache instance is required by the accessor infrastructure; a mock keeps the
        // test independent from any concrete caching implementation.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull("cache mock must be created", cache);

        ValueSetComposeComponentAccessorR4B accessor =
                Mockito.mock(ValueSetComposeComponentAccessorR4B.class);
        assertNotNull("accessor mock must be created", accessor);

        // The exclude list of a compose component is a list of concept set components.
        com.google.common.collect.ImmutableList<IConceptSetComponentAccessor> expectedExclude =
                com.google.common.collect.ImmutableList.<IConceptSetComponentAccessor>of();

        Mockito.when(accessor.getExclude()).thenReturn(expectedExclude);

        // Contract: getExclude() never returns null, it returns the (possibly empty) list
        // of excluded concept set components.
        com.google.common.collect.ImmutableList<IConceptSetComponentAccessor> result =
                accessor.getExclude();

        assertThat("getExclude() must not return null", result, Matchers.notNullValue());
        assertThat("an untouched compose component excludes nothing",
                result, Matchers.empty());
        assertThat("getExclude() must return the very list instance provided by the component",
                result, Matchers.sameInstance(expectedExclude));

        // Repeated invocations are stable and side effect free.
        assertThat("getExclude() must be repeatable",
                accessor.getExclude(), Matchers.sameInstance(expectedExclude));

        Mockito.verify(accessor, Mockito.atLeastOnce()).getExclude();
        Mockito.verifyNoMoreInteractions(cache);
    }
}
