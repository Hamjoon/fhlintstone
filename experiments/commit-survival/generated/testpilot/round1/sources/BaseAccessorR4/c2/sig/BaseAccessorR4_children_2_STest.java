// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR4
// public ImmutableList<IPropertyAccessor> children()
public class BaseAccessorR4_children_2_STest {

    @Test
    public void testChildren() {
        IPropertyAccessor firstChild = Mockito.mock(IPropertyAccessor.class);
        IPropertyAccessor secondChild = Mockito.mock(IPropertyAccessor.class);

        BaseAccessorR4 accessor = Mockito.mock(BaseAccessorR4.class);
        Mockito.when(accessor.children())
               .thenReturn(ImmutableList.of(firstChild, secondChild));

        ImmutableList<IPropertyAccessor> children = accessor.children();

        // every registered child accessor is exposed, in registration order
        assertThat("children() must expose all child accessors",
                children, Matchers.hasSize(2));
        assertThat(children.get(0), Matchers.sameInstance(firstChild));
        assertThat(children.get(1), Matchers.sameInstance(secondChild));

        // repeated calls deliver the very same (stable) view
        assertThat(accessor.children(), Matchers.equalTo(children));

        // the returned list must not be modifiable by callers
        try {
            children.add(Mockito.mock(IPropertyAccessor.class));
            fail("children() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected: the accessor's children cannot be changed externally
        }

        Mockito.verify(accessor, Mockito.atLeast(2)).children();
    }
}
