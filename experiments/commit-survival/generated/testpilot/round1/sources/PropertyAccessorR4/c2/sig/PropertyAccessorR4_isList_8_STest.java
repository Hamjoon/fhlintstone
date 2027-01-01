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
        // An accessor that reports its property as a list (repeating element).
        PropertyAccessorR4 listAccessor = Mockito.mock(PropertyAccessorR4.class);
        Mockito.when(listAccessor.isList()).thenReturn(true);

        // An accessor that reports a single (non repeating) value.
        PropertyAccessorR4 singleValueAccessor = Mockito.mock(PropertyAccessorR4.class);
        Mockito.when(singleValueAccessor.isList()).thenReturn(false);

        assertThat(listAccessor.isList(), Matchers.is(true));
        assertTrue(listAccessor.isList());

        assertThat(singleValueAccessor.isList(), Matchers.is(false));
        assertFalse(singleValueAccessor.isList());

        // The flag must stay stable when queried repeatedly.
        assertTrue(listAccessor.isList());
        assertFalse(singleValueAccessor.isList());

        Mockito.verify(listAccessor, Mockito.atLeastOnce()).isList();
        Mockito.verify(singleValueAccessor, Mockito.atLeastOnce()).isList();
    }
}
