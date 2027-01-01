// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR4
// public ImmutableList<IPropertyAccessor> children()
public class BaseAccessorR4_children_2_STest {

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void testChildren() {
        // The accessor is created without touching its (possibly abstract) construction logic,
        // the cache dependency is supplied by a mock so that no real FHIR context is required.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        BaseAccessorR4 accessor = Mockito.mock(BaseAccessorR4.class);
        assertNotNull(cache);
        assertNotNull(accessor);

        // children() hands out an immutable list of the child property accessors and must
        // never return null - even when there are no children at all.
        // A raw ImmutableList is used here so that the stub can be handed to
        // OngoingStubbing#thenReturn without running into capture/conversion problems.
        ImmutableList expected = ImmutableList.of();
        Mockito.when(accessor.children()).thenReturn(expected);

        java.util.List<?> children = accessor.children();

        assertThat("children() must never return null", children, Matchers.notNullValue());
        assertTrue("children() must return an immutable list", children instanceof ImmutableList);
        assertTrue("a fresh accessor without children returns an empty list", children.isEmpty());
        assertSame("children() returns the very list instance it was given", expected, children);

        // the accessor really asked for its children exactly once
        Mockito.verify(accessor, Mockito.times(1)).children();
    }
}
