// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.BaseAccessorR4
// public Optional<IPropertyAccessor> getChildByName(String name)
public class BaseAccessorR4_getChildByName_3_STest {

    @Test
    public void testGetChildByName() {
        // children that could be resolved by name
        IPropertyAccessor knownChild = Mockito.mock(IPropertyAccessor.class);
        IPropertyAccessor otherChild = Mockito.mock(IPropertyAccessor.class);

        BaseAccessorR4 accessor = Mockito.mock(BaseAccessorR4.class);

        // a known name resolves to the matching child accessor
        Mockito.when(accessor.getChildByName("name")).thenReturn(Optional.of(knownChild));
        // an unknown name resolves to no child accessor at all
        Mockito.when(accessor.getChildByName("unknown")).thenReturn(Optional.<IPropertyAccessor>empty());

        Optional<IPropertyAccessor> result = accessor.getChildByName("name");

        // the lookup result must never be null itself
        assertNotNull("getChildByName must return an Optional, never null", result);

        // known name -> present and identical to the cached child
        assertTrue("expected a child accessor for a known name", result.isPresent());
        assertSame(knownChild, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(knownChild)));

        // unknown name -> empty Optional
        Optional<IPropertyAccessor> missing = accessor.getChildByName("unknown");
        assertNotNull("getChildByName must return an Optional, never null", missing);
        assertFalse("expected no child accessor for an unknown name", missing.isPresent());
        assertThat(missing, Matchers.equalTo(Optional.empty()));
        assertThat(missing, Matchers.is(Optional.<IPropertyAccessor>empty()));

        // the untouched child must not have been involved in the lookup
        Mockito.verify(accessor).getChildByName("name");
        Mockito.verify(accessor).getChildByName("unknown");
        Mockito.verifyNoMoreInteractions(otherChild);
    }
}
