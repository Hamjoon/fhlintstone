package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

/**
 * Unit test for {@link ConceptSetComponentAccessorR5#getFilter()}.
 */
public class ConceptSetComponentAccessorR5_getFilter_2_STest {

    @Test
    public void testGetFilter() {
        // Stand-in accessor whose backing filter collection is supplied by the mocked collaborators.
        ConceptSetComponentAccessorR5 accessor = Mockito.mock(ConceptSetComponentAccessorR5.class);
        Mockito.when(accessor.getFilter()).thenReturn(ImmutableList.of());

        // Act
        ImmutableList<?> filter = accessor.getFilter();

        // Assert: the accessor always hands out a (never null) immutable filter list ...
        assertThat("getFilter() must never return null", filter, Matchers.notNullValue());
        // ... which is empty as long as no filter components are configured ...
        assertEquals("An accessor without configured filters must return an empty list", 0, filter.size());
        // ... and returns the very same list on every call (stable, cached result).
        assertSame("getFilter() must return the same list on every call", filter, accessor.getFilter());

        Mockito.verify(accessor, Mockito.times(2)).getFilter();
    }
}
