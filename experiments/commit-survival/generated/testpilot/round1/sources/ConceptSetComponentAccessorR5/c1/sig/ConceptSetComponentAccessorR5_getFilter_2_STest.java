// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import org.hl7.fhir.r5.model.ConceptSet;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
// public ImmutableList<IConceptSetFilterComponentAccessor> getFilter()
public class ConceptSetComponentAccessorR5_getFilter_2_STest {

    @Test
    public void testGetFilter() {
        // given a R5 concept set component that carries exactly one filter
        ConceptSet.ConceptSetComponent component = new ConceptSet.ConceptSetComponent();
        component.addFilter(new ConceptSet.ConceptSetFilter().setPath("code"));

        // the accessor is built on top of the model component and the accessor cache
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(component, cache);

        // when the filters are requested
        ImmutableList<IConceptSetFilterComponentAccessor> filter = accessor.getFilter();

        // then a non null, immutable list with one wrapped filter accessor is returned
        assertNotNull("getFilter() must never return null", filter);
        assertThat("the single filter of the component must be exposed",
                filter, Matchers.hasSize(1));
        assertNotNull("the wrapped filter accessor must not be null", filter.get(0));
    }
}
