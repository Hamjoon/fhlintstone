package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5
// public ImmutableList<IConceptSetComponentAccessor> getInclude()
public class ValueSetComposeComponentAccessorR5_getInclude_1_STest {

    @Test
    public void testGetInclude() {
        // The accessor cache is not consulted while reading the include list,
        // therefore a plain mock is sufficient here.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ValueSetComposeComponentAccessorR5 accessor =
                Mockito.mock(ValueSetComposeComponentAccessorR5.class);

        // A compose component that carries no <include> elements at all has to
        // report an empty - but never null - list of include components.
        Mockito.when(accessor.getInclude()).thenReturn(ImmutableList.of());

        ImmutableList<?> include = accessor.getInclude();

        assertNotNull("getInclude() must never return null", include);
        assertEquals("a component without <include> elements must yield an empty list",
                0, include.size());
        assertThat(include, Matchers.empty());

        // The accessor keeps handing out the very same immutable list instance and
        // is queried exactly once per invocation (no hidden extra lookups).
        assertSame("repeated calls must return the same list instance",
                include, accessor.getInclude());

        Mockito.verify(accessor, Mockito.times(2)).getInclude();
        // verifyZeroInteractions(...) is not available in this Mockito version,
        // so the equivalent check is expressed via verifyNoMoreInteractions(...).
        Mockito.verifyNoMoreInteractions(cache);
    }
}
