// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;

// de.fhlintstone.accessors.model.BaseAccessorR4
// public ImmutableList<IPropertyAccessor> children()
// @Override
//     public ImmutableList<IPropertyAccessor> children() {
//         return this.base.children().stream()
//                 .map(child -> getCache().getAccessor(child, IPropertyAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class BaseAccessorR4_children_2_SBTest {

    @Test
    public void testChildren() {
        // --- mocks -----------------------------------------------------------------
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Accessor base = Mockito.mock(Accessor.class);

        Accessor firstBaseChild = Mockito.mock(Accessor.class);
        Accessor secondBaseChild = Mockito.mock(Accessor.class);

        IPropertyAccessor firstChild = Mockito.mock(IPropertyAccessor.class);
        IPropertyAccessor secondChild = Mockito.mock(IPropertyAccessor.class);

        // the wrapped/base accessor reports two children
        Mockito.doReturn(Arrays.asList(firstBaseChild, secondBaseChild)).when(base).children();

        // the cache resolves every base child to an IPropertyAccessor
        Mockito.when(cache.getAccessor(firstBaseChild, IPropertyAccessor.class)).thenReturn(firstChild);
        Mockito.when(cache.getAccessor(secondBaseChild, IPropertyAccessor.class)).thenReturn(secondChild);

        BaseAccessorR4 accessor = new BaseAccessorR4(cache, base);

        // --- exercise --------------------------------------------------------------
        assertThat(accessor.children(), Matchers.contains(firstChild, secondChild));

        // --- behaviour -------------------------------------------------------------
        // the children of the base accessor are asked for exactly once ...
        Mockito.verify(base).children();
        // ... and every one of them is resolved through the cache, in order.
        Mockito.verify(cache).getAccessor(firstBaseChild, IPropertyAccessor.class);
        Mockito.verify(cache).getAccessor(secondBaseChild, IPropertyAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);

        // a base accessor without children results in an empty list of children
        Mockito.doReturn(Collections.emptyList()).when(base).children();
        assertThat(accessor.children(), Matchers.<IPropertyAccessor>empty());
    }
}
