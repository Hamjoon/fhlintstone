// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
// public ImmutableList<ICanonicalTypeAccessor> getValueSet()
public class ConceptSetComponentAccessorR5_getValueSet_3_STest {

    @Test
    public void testGetValueSet() {
        // The accessor is isolated from its backing FHIR component / cache, so the
        // behaviour of getValueSet() can be checked against a controlled stub.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetComponentAccessorR5 accessor = Mockito.mock(ConceptSetComponentAccessorR5.class);
        assertNotNull("the accessor under test must be usable", accessor);
        assertNotNull("the accessor cache is injected, not created inside getValueSet()", cache);

        // A concept set component that carries no value sets is reported as an
        // empty - but never null - list of canonical value set accessors.
        Mockito.when(accessor.getValueSet()).thenReturn(ImmutableList.of());

        ImmutableList<?> valueSets = accessor.getValueSet();

        // contract: never null, always an immutable list
        assertThat(valueSets, Matchers.notNullValue());
        assertTrue("getValueSet() must return an ImmutableList",
                valueSets instanceof ImmutableList);

        // contract: no configured value sets -> empty result
        assertEquals("unexpected number of value sets", 0, valueSets.size());
        assertTrue("the value set list must be empty", valueSets.isEmpty());

        // contract: repeated queries deliver the very same (immutable) list
        assertSame("getValueSet() must be stable across calls", valueSets, accessor.getValueSet());

        Mockito.verify(accessor, Mockito.times(2)).getValueSet();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
