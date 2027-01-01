// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;

import com.google.common.collect.ImmutableList;

import org.hl7.fhir.r5.model.ValueSet;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5
// public ImmutableList<IConceptSetComponentAccessor> getExclude()
// @Override
//     public ImmutableList<IConceptSetComponentAccessor> getExclude() {
//         return this.composeComponent.getExclude().stream()
//                 .map(exclude -> getCache().getAccessor(exclude, IConceptSetComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ValueSetComposeComponentAccessorR5_getExclude_2_SBTest {

    @Test
    public void testGetExclude() {
        // given - the wrapped FHIR R5 compose component holds two exclude filters
        ValueSet.ConceptSetFilter firstFilter = new ValueSet.ConceptSetFilter();
        ValueSet.ConceptSetFilter secondFilter = new ValueSet.ConceptSetFilter();

        ValueSet.Compose.Component composeComponent = new ValueSet.Compose.Component();
        composeComponent.setExclude(Arrays.asList(firstFilter, secondFilter));

        // the accessors the cache hands out for the single exclude filters
        IConceptSetComponentAccessor firstAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor secondAccessor = Mockito.mock(IConceptSetComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstFilter, IConceptSetComponentAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondFilter, IConceptSetComponentAccessor.class)).thenReturn(secondAccessor);

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(composeComponent, cache);

        // when
        ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();

        // then - every exclude element is resolved through the cache, in original order
        assertNotNull("getExclude() must never return null", exclude);
        assertEquals(2, exclude.size());
        assertThat(exclude, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(composeComponent).getExclude();
        Mockito.verify(cache).getAccessor(firstFilter, IConceptSetComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondFilter, IConceptSetComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }
}
