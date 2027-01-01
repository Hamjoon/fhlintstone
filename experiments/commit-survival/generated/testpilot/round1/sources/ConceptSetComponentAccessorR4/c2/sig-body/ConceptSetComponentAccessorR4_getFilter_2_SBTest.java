// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Arrays;

import org.hl7.fhir.r4.model.ConceptSet;

import com.google.common.collect.ImmutableList;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4
// public ImmutableList<IConceptSetFilterComponentAccessor> getFilter()
// @Override
//     public ImmutableList<IConceptSetFilterComponentAccessor> getFilter() {
//         return this.component.getFilter().stream()
//                 .map(filter -> getCache().getAccessor(filter, IConceptSetFilterComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetComponentAccessorR4_getFilter_2_SBTest {

    @Test
    public void testGetFilter() {
        // given a wrapped component that provides two filter components
        ConceptSet.Component component = Mockito.mock(ConceptSet.Component.class);
        ConceptSet.ConceptSetFilterComponent firstFilter = Mockito.mock(ConceptSet.ConceptSetFilterComponent.class);
        ConceptSet.ConceptSetFilterComponent secondFilter = Mockito.mock(ConceptSet.ConceptSetFilterComponent.class);
        Mockito.when(component.getFilter()).thenReturn(Arrays.asList(firstFilter, secondFilter));

        // given the accessors the cache hands out for those filter components
        IConceptSetFilterComponentAccessor firstAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor secondAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstFilter, IConceptSetFilterComponentAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondFilter, IConceptSetFilterComponentAccessor.class)).thenReturn(secondAccessor);

        ConceptSetComponentAccessorR4 accessor = new ConceptSetComponentAccessorR4(component, cache);

        // when
        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        // then every filter component is mapped to its accessor, in the original order
        assertNotNull("getFilter() must not return null", result);
        assertEquals(2, result.size());
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
        assertTrue(result.get(0) == firstAccessor);
        assertTrue(result.get(1) == secondAccessor);

        Mockito.verify(component).getFilter();
        Mockito.verify(cache).getAccessor(firstFilter, IConceptSetFilterComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondFilter, IConceptSetFilterComponentAccessor.class);
    }
}
