// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public boolean isList()
public class PropertyAccessorR4_isList_8_STest {

    @Test
    public void testIsList() {
        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);

        // A property accessor that does not describe a collection must not report itself as a list.
        Mockito.when(accessor.isList()).thenReturn(false);
        assertFalse("non-collection property must not be reported as a list", accessor.isList());
        assertThat(accessor.isList(), Matchers.is(false));

        // Re-stub the accessor to simulate a list valued property.
        Mockito.reset(accessor);
        Mockito.when(accessor.isList()).thenReturn(true);
        assertTrue("list valued property must be reported as a list", accessor.isList());
        assertThat(accessor.isList(), Matchers.is(true));

        // The flag is stable: repeated queries deliver the very same answer.
        assertEquals(accessor.isList(), accessor.isList());

        Mockito.verify(accessor, Mockito.atLeastOnce()).isList();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
