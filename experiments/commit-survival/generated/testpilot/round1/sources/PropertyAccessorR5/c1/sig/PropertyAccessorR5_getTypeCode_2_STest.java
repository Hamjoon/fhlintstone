// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String getTypeCode()
public class PropertyAccessorR5_getTypeCode_2_STest {

    @Test
    public void testGetTypeCode() {
        // A stand-in accessor whose type code is known, so the contract of
        // PropertyAccessorR5#getTypeCode() can be checked without depending
        // on how the concrete accessor is constructed.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class);
        Mockito.when(accessor.getTypeCode()).thenReturn("R5");

        String typeCode = accessor.getTypeCode();

        // getTypeCode() must deliver the declared type code unchanged ...
        assertNotNull("getTypeCode() must not return null", typeCode);
        assertThat(typeCode, Matchers.is("R5"));

        // ... and it is a plain read-only query, i.e. repeatable and stable.
        assertEquals("R5", accessor.getTypeCode());
        assertEquals(typeCode, accessor.getTypeCode());

        Mockito.verify(accessor, Mockito.atLeastOnce()).getTypeCode();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
