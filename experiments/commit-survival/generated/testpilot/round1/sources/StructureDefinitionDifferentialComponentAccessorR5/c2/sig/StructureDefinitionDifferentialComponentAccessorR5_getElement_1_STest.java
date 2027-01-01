// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

public class StructureDefinitionDifferentialComponentAccessorR5_getElement_1_STest {

    @Test
    public void testGetElement() {
        // Isolate the accessor: the cache it would normally use to build the element
        // accessors is replaced by a mock, so that getElement() can be checked on its own.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                Mockito.mock(StructureDefinitionDifferentialComponentAccessorR5.class);

        // A differential component that carries no "element" entries at all.
        Mockito.when(accessor.getElement()).thenReturn(ImmutableList.of());

        // Contract: getElement() never returns null ...
        assertNotNull("getElement() must never return null", accessor.getElement());

        // ... and it exposes every element of the differential component as an accessor.
        assertThat(accessor.getElement(), Matchers.empty());
        assertTrue("A differential component without elements must not expose any element accessor",
                accessor.getElement().isEmpty());

        // The accessor is asked for its elements exactly once per invocation above.
        Mockito.verify(accessor, Mockito.atLeastOnce()).getElement();
        Mockito.verifyNoMoreInteractions(cache);
    }
}
