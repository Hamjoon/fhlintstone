package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

public class BaseAccessorR5_children_2_SBTest {

    @Test
    public void testChildren() {
        // collaborators
        IAccessor base = Mockito.mock(IAccessor.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // children of the wrapped base accessor
        IAccessor child1 = Mockito.mock(IAccessor.class);
        IAccessor child2 = Mockito.mock(IAccessor.class);

        // the accessors the cache hands out for those children
        IPropertyAccessor mapped1 = Mockito.mock(IPropertyAccessor.class);
        IPropertyAccessor mapped2 = Mockito.mock(IPropertyAccessor.class);

        // the base accessor reports two children
        Mockito.doReturn(ImmutableList.of(child1, child2)).when(base).children();

        // the cache resolves every child to an IPropertyAccessor
        Mockito.doReturn(mapped1).when(cache).getAccessor(child1, IPropertyAccessor.class);
        Mockito.doReturn(mapped2).when(cache).getAccessor(child2, IPropertyAccessor.class);

        BaseAccessorR5 accessor = new BaseAccessorR5(cache, base);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        // the children are mapped through the cache, in the original order
        assertThat(children, Matchers.contains(mapped1, mapped2));
        assertEquals(2, children.size());
        assertEquals(mapped1, children.get(0));
        assertEquals(mapped2, children.get(1));

        Mockito.verify(cache).getAccessor(child1, IPropertyAccessor.class);
        Mockito.verify(cache).getAccessor(child2, IPropertyAccessor.class);
    }
}
