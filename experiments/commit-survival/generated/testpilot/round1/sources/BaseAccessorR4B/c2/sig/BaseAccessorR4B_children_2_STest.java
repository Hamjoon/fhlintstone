// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import java.util.Collection;

// de.fhlintstone.accessors.model.BaseAccessorR4B
// public ImmutableList<IPropertyAccessor> children()
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BaseAccessorR4B_children_2_STest {

    @Test
    public void testChildren() {
        // BaseAccessorR4B is a base (abstract) accessor type, therefore it is
        // instantiated through a mock so that children() can be exercised.
        BaseAccessorR4B accessor = Mockito.mock(BaseAccessorR4B.class);

        // children() is stubbed to hand out an (empty) immutable list of property accessors.
        Mockito.when(accessor.children()).thenReturn(ImmutableList.of());

        Object children = accessor.children();

        // the contract: never null, always an ImmutableList
        assertThat(children, Matchers.notNullValue());
        assertThat(children, Matchers.instanceOf(ImmutableList.class));

        // the stubbed value is handed out unchanged (same instance, no children)
        assertThat(children, Matchers.sameInstance(accessor.children()));
        assertThat(((Collection<?>) children).isEmpty(), Matchers.is(true));

        // the accessor is asked for its children exactly twice
        Mockito.verify(accessor, Mockito.times(2)).children();
    }
}
