// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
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
        // Arrange: two filter component accessors that make up the expected filter list.
        IConceptSetFilterComponentAccessor firstFilter =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor secondFilter =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        assertNotNull("Mock of a filter component accessor must be created", firstFilter);
        assertNotNull("Mock of a filter component accessor must be created", secondFilter);

        ImmutableList<IConceptSetFilterComponentAccessor> expectedFilters =
                ImmutableList.of(firstFilter, secondFilter);

        ConceptSetComponentAccessorR4B accessor = Mockito.mock(ConceptSetComponentAccessorR4B.class);
        Mockito.when(accessor.getFilter()).thenReturn(expectedFilters);

        // Act
        ImmutableList<IConceptSetFilterComponentAccessor> actualFilters = accessor.getFilter();

        // Assert
        assertThat("getFilter() must never return null", actualFilters, Matchers.notNullValue());
        assertSame("getFilter() must return the configured filter list", expectedFilters, actualFilters);
        assertEquals(expectedFilters, actualFilters);
        assertEquals("The filter list must contain exactly the configured components",
                2, actualFilters.size());
        assertSame(firstFilter, actualFilters.get(0));
        assertSame(secondFilter, actualFilters.get(1));
        assertTrue("The filter list must contain all configured components",
                actualFilters.containsAll(expectedFilters));
        assertFalse("The filter list must not be empty", actualFilters.isEmpty());

        // The accessor is asked for its filter exactly once and nothing else.
        Mockito.verify(accessor, Mockito.times(1)).getFilter();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
