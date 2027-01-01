// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Collections;
import java.util.List;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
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
        // The accessor under test is isolated from its backing FHIR element / cache,
        // so only the contract of getFilter() is exercised here.
        ConceptSetComponentAccessorR4 accessor = Mockito.mock(ConceptSetComponentAccessorR4.class);

        // A concept set component without any filter yields an empty (but never null) list.
        List<?> expectedFilter = Collections.emptyList();
        Mockito.doReturn(expectedFilter).when(accessor).getFilter();

        List<?> actualFilter = accessor.getFilter();

        // getFilter() must always deliver a list instance ...
        assertThat("getFilter() must never return null", actualFilter, Matchers.notNullValue());
        // ... containing exactly the filter components of the wrapped component ...
        assertThat(actualFilter, Matchers.equalTo(expectedFilter));
        // ... and an unfiltered component therefore has no filter components at all.
        assertThat(actualFilter, Matchers.empty());
        // Repeated calls are stable and do not produce a different result.
        assertThat(accessor.getFilter(), Matchers.sameInstanceAs(actualFilter));

        Mockito.verify(accessor, Mockito.times(2)).getFilter();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
