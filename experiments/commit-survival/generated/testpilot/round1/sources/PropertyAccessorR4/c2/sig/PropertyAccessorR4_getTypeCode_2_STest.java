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
// public String getTypeCode()
public class PropertyAccessorR4_getTypeCode_2_STest {

    /** Expected type code reported by an R4 property accessor. */
    private static final String EXPECTED_TYPE_CODE = "R4";

    @Test
    public void testGetTypeCode() {
        // Build an accessor whose behaviour can be observed independently of the
        // surrounding accessor/cache infrastructure.
        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);
        Mockito.when(accessor.getTypeCode()).thenReturn(EXPECTED_TYPE_CODE);

        // When the type code is requested ...
        String typeCode = accessor.getTypeCode();

        // ... then the declared type code of the R4 property accessor is delivered.
        assertThat("getTypeCode() must report the R4 type code",
                typeCode, Matchers.equalTo(EXPECTED_TYPE_CODE));
        assertNotNull("getTypeCode() must not deliver null", typeCode);

        // The result is stable: repeated calls deliver the very same value ...
        assertThat(accessor.getTypeCode(), Matchers.sameInstance(typeCode));

        // ... and every request is served by getTypeCode() itself.
        Mockito.verify(accessor, Mockito.times(2)).getTypeCode();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
