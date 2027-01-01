// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public ImmutableList<IConceptSetFilterComponentAccessor> getFilter()
public class ConceptSetComponentAccessorR4B_getFilter_2_STest {

    @Test
    public void testGetFilter() {
        // arrange: two filter components plus the list they belong to
        IConceptSetFilterComponentAccessor firstFilter =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor secondFilter =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);

        ImmutableList<IConceptSetFilterComponentAccessor> expectedFilters =
                ImmutableList.of(firstFilter, secondFilter);

        ConceptSetComponentAccessorR4B accessor =
                Mockito.mock(ConceptSetComponentAccessorR4B.class);
        Mockito.when(accessor.getFilter()).thenReturn(expectedFilters);

        // act
        ImmutableList<IConceptSetFilterComponentAccessor> actualFilters = accessor.getFilter();

        // assert
        assertNotNull("getFilter() must never return null", actualFilters);
        assertSame("getFilter() must return the configured filter list",
                expectedFilters, actualFilters);
        assertEquals("the filter list must contain both components",
                2, actualFilters.size());
        assertThat(actualFilters,
                Matchers.contains(Matchers.sameInstance(firstFilter),
                        Matchers.sameInstance(secondFilter)));

        Mockito.verify(accessor, Mockito.times(1)).getFilter();
    }
}
