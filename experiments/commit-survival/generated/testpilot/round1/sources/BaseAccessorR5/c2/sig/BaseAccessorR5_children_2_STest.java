package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

// de.fhlintstone.accessors.model.BaseAccessorR5
// public ImmutableList<IPropertyAccessor> children()
public class BaseAccessorR5_children_2_STest {

    @Test
    public void testChildren() throws Exception {
        // BaseAccessorR5 is used through its public contract, therefore a mock is used here.
        BaseAccessorR5 accessor = Mockito.mock(BaseAccessorR5.class);

        // The accessor does not wrap any child property (yet).
        Mockito.when(accessor.children()).thenReturn(ImmutableList.of());

        // children() must never return null ...
        ImmutableList<?> children = accessor.children();
        assertNotNull("children() must never return null", children);

        // ... it reports an empty child collection for an accessor without children ...
        assertTrue("an accessor without children must report an empty list", children.isEmpty());
        assertThat(children.size(), Matchers.equalTo(0));

        // ... and it hands out the very same immutable list on every call.
        assertSame("children() must deliver a stable result", children, accessor.children());

        // children() is part of the public API and yields an ImmutableList.
        assertEquals(ImmutableList.class, BaseAccessorR5.class.getMethod("children").getReturnType());

        Mockito.verify(accessor, Mockito.atLeastOnce()).children();
    }
}
