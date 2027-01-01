// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR4B
// public ImmutableList<IPropertyAccessor> children()
// @Override
//     public ImmutableList<IPropertyAccessor> children() {
//         return this.base.children().stream()
//                 .map(child -> getCache().getAccessor(child, IPropertyAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class BaseAccessorR4B_children_2_SBTest {

    @Test
    public void testChildren() {
        // the "raw" child accessors that are delivered by the wrapped base accessor
        IPropertyAccessor rawChild1 = Mockito.mock(IPropertyAccessor.class);
        IPropertyAccessor rawChild2 = Mockito.mock(IPropertyAccessor.class);

        // the property accessors the cache hands out for those raw children
        IPropertyAccessor child1 = Mockito.mock(IPropertyAccessor.class);
        IPropertyAccessor child2 = Mockito.mock(IPropertyAccessor.class);

        // the wrapped base accessor - it is the accessor type that actually declares
        // children(), therefore it is mocked as an IPropertyAccessor (not as Accessor)
        IPropertyAccessor base = Mockito.mock(IPropertyAccessor.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // the base accessor reports two children
        Mockito.doReturn(ImmutableList.of(rawChild1, rawChild2)).when(base).children();

        // the cache resolves them (in order) to property accessors
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class)))
                .thenReturn(child1, child2);

        // the constructor takes the cache first and the wrapped base accessor second
        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, base);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        // the accessor must never return null and must map every child
        assertNotNull("children() must not return null", children);
        assertEquals("every child of the base accessor must be mapped", 2, children.size());

        // the raw children are replaced by the cached property accessors, order preserved
        assertThat(children, Matchers.contains(child1, child2));

        // the cache was asked exactly once per child, always for IPropertyAccessor
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class));
    }
}
