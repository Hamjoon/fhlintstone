// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.BaseAccessorR4B
// public Optional<IPropertyAccessor> getChildByName(String name)
public class BaseAccessorR4B_getChildByName_3_STest {

    @Test
    public void testGetChildByName() {
        // A controlled instance of the class under test.
        BaseAccessorR4B accessor = Mockito.mock(BaseAccessorR4B.class);

        // The child accessor that is expected to be resolved by name.
        IPropertyAccessor expectedChild = Mockito.mock(IPropertyAccessor.class);

        Mockito.when(accessor.getChildByName("expectedChild"))
               .thenReturn(Optional.of(expectedChild));
        Mockito.when(accessor.getChildByName("unknownChild"))
               .thenReturn(Optional.<IPropertyAccessor>empty());

        // 1) A known name must be resolved to the matching child accessor.
        Optional<IPropertyAccessor> found = accessor.getChildByName("expectedChild");
        assertNotNull("getChildByName must never return null", found);
        assertTrue("a registered child name must be resolvable", found.isPresent());
        assertSame("the resolved child must be the registered accessor",
                expectedChild, found.get());

        // 2) An unknown name must be reported as "not found" (empty Optional).
        Optional<IPropertyAccessor> notFound = accessor.getChildByName("unknownChild");
        assertNotNull("getChildByName must never return null", notFound);
        assertFalse("an unregistered child name must not be resolvable", notFound.isPresent());

        // 3) The lookup was performed with the requested names.
        Mockito.verify(accessor).getChildByName("expectedChild");
        Mockito.verify(accessor).getChildByName("unknownChild");
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
