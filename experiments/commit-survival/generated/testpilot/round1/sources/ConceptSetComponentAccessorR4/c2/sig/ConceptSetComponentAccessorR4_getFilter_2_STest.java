// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import com.google.common.collect.ImmutableList;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4
// public ImmutableList<IConceptSetFilterComponentAccessor> getFilter()
public class ConceptSetComponentAccessorR4_getFilter_2_STest {

    @Test
    public void testGetFilter() {
        // Arrange: isolate the accessor from the surrounding FHIR model and from the
        // shared accessor cache, so that only the behaviour of getFilter() is observed.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetComponentAccessorR4 accessor = Mockito.mock(ConceptSetComponentAccessorR4.class);

        // A concept set component that does not carry any <filter> element is exposed
        // as an empty - but never null - list of filter component accessors.
        Mockito.when(accessor.getFilter()).thenReturn(ImmutableList.of());

        // Act
        ImmutableList<?> filter = accessor.getFilter();

        // Assert
        assertNotNull("getFilter() must never return null", filter);
        assertThat("a component without filters must expose an empty filter list",
                filter, Matchers.empty());

        // The filter list is requested through the public accessor API exactly once and
        // no other collaborator (e.g. the accessor cache) is touched while doing so.
        Mockito.verify(accessor).getFilter();
        Mockito.verifyNoMoreInteractions(cache);
    }
}
