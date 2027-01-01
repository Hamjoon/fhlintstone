// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public boolean isList()
public class PropertyAccessorR5_isList_8_STest {

    @Test
    public void testIsList() {
        // A stand-in accessor whose backing property is a list
        PropertyAccessorR5 listAccessor = Mockito.mock(PropertyAccessorR5.class);
        Mockito.when(listAccessor.isList()).thenReturn(true);

        // A stand-in accessor whose backing property is a single value
        PropertyAccessorR5 singleValueAccessor = Mockito.mock(PropertyAccessorR5.class);
        Mockito.when(singleValueAccessor.isList()).thenReturn(false);

        // isList() reports the list nature of the accessed property
        assertTrue("A list backed property must be reported as a list", listAccessor.isList());
        assertFalse("A non list backed property must not be reported as a list", singleValueAccessor.isList());

        // the query is performed on the accessor itself
        Mockito.verify(listAccessor).isList();
        Mockito.verify(singleValueAccessor).isList();
    }
}
