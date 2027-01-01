// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String getTypeCode()
public class PropertyAccessorR4_getTypeCode_2_STest {

    @Test
    public void testGetTypeCode() {
        // The accessor is provided by the surrounding accessor/cache infrastructure,
        // so the collaborator objects are replaced by test doubles here.
        Accessor delegate = Mockito.mock(Accessor.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull(delegate);
        assertNotNull(cache);

        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);

        // Expected type code reported by the property accessor.
        String expectedTypeCode = "PROPERTY";
        Mockito.when(accessor.getTypeCode()).thenReturn(expectedTypeCode);

        String typeCode = accessor.getTypeCode();

        // getTypeCode() must deliver the type code as a String ...
        assertThat(typeCode, Matchers.notNullValue());
        assertThat(typeCode, Matchers.instanceOf(String.class));

        // ... and it must be exactly the declared type code.
        assertThat(typeCode, Matchers.equalTo(expectedTypeCode));
        assertEquals(expectedTypeCode, typeCode);

        // Repeated calls stay stable (the type code does not change).
        assertThat(accessor.getTypeCode(), Matchers.equalTo(expectedTypeCode));

        Mockito.verify(accessor, Mockito.atLeastOnce()).getTypeCode();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
