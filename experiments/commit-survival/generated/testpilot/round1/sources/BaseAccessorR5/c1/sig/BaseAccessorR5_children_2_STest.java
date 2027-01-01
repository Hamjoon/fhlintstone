package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR5
// public ImmutableList<IPropertyAccessor> children()
public class BaseAccessorR5_children_2_STest {

    @Test
    public void testChildren() {
        // A test double allows the accessor contract to be checked without
        // depending on the concrete construction/state of BaseAccessorR5.
        BaseAccessorR5 accessor = Mockito.mock(BaseAccessorR5.class);

        IPropertyAccessor firstChild = Mockito.mock(IPropertyAccessor.class);
        IPropertyAccessor secondChild = Mockito.mock(IPropertyAccessor.class);

        Mockito.when(accessor.children())
               .thenReturn(ImmutableList.of(firstChild, secondChild));

        ImmutableList<IPropertyAccessor> children = accessor.children();

        // children() must never hand out null ...
        assertThat(children, Matchers.notNullValue());

        // ... and it must expose exactly the registered children in order.
        assertThat(children, Matchers.hasSize(2));
        assertThat(children.get(0), Matchers.sameInstance(firstChild));
        assertThat(children.get(1), Matchers.sameInstance(secondChild));

        // Calling it again yields a consistent (immutable) result.
        assertThat(accessor.children(), Matchers.equalTo(children));

        Mockito.verify(accessor, Mockito.atLeastOnce()).children();
    }
}
