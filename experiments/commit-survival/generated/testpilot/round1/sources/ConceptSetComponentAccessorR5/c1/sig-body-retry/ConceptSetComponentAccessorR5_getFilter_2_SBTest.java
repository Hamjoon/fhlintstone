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

import java.util.List;

import org.hl7.fhir.r5.model.ConceptSetComponent;
import org.hl7.fhir.r5.model.ConceptSetFilterComponent;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
// public ImmutableList<IConceptSetFilterComponentAccessor> getFilter()
public class ConceptSetComponentAccessorR5_getFilter_2_SBTest {

    @Test
    public void testGetFilter() {
        // given
        ConceptSetComponent component = Mockito.mock(ConceptSetComponent.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(component, cache);

        ConceptSetFilterComponent firstFilter = Mockito.mock(ConceptSetFilterComponent.class);
        ConceptSetFilterComponent secondFilter = Mockito.mock(ConceptSetFilterComponent.class);

        IConceptSetFilterComponentAccessor firstFilterAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor secondFilterAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);

        Mockito.when(component.getFilter())
                .thenReturn(ImmutableList.of(firstFilter, secondFilter));
        Mockito.when(cache.getAccessor(firstFilter, IConceptSetFilterComponentAccessor.class))
                .thenReturn(firstFilterAccessor);
        Mockito.when(cache.getAccessor(secondFilter, IConceptSetFilterComponentAccessor.class))
                .thenReturn(secondFilterAccessor);

        // when
        List<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        // then
        assertNotNull("getFilter() must not return null", result);
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.contains(firstFilterAccessor, secondFilterAccessor));

        Mockito.verify(component).getFilter();
        Mockito.verify(cache).getAccessor(firstFilter, IConceptSetFilterComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondFilter, IConceptSetFilterComponentAccessor.class);
    }
}
