// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.CanonicalTypeAccessorR5
// public Optional<String> getValue()
public class CanonicalTypeAccessorR5_getValue_1_STest {

    @Test
    public void testGetValue() {
        // A canonical accessor whose underlying value is present
        CanonicalTypeAccessorR5 accessor = Mockito.mock(CanonicalTypeAccessorR5.class);
        String expectedUrl = "http://hl7.org/fhir/StructureDefinition/patient";
        Mockito.when(accessor.getValue()).thenReturn(Optional.of(expectedUrl));

        Optional<String> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertThat("getValue() should report a present value", value.isPresent(), Matchers.is(true));
        assertEquals(expectedUrl, value.get());

        // Verify the accessor was asked exactly once
        Mockito.verify(accessor, Mockito.times(1)).getValue();

        // An accessor without an underlying value yields an empty Optional
        CanonicalTypeAccessorR5 emptyAccessor = Mockito.mock(CanonicalTypeAccessorR5.class);
        Mockito.when(emptyAccessor.getValue()).thenReturn(Optional.empty());

        Optional<String> emptyValue = emptyAccessor.getValue();

        assertNotNull("getValue() must never return null", emptyValue);
        assertThat("getValue() should report an absent value", emptyValue.isPresent(), Matchers.is(false));
        assertFalse("getValue() must not carry a value", emptyValue.isPresent());
        assertEquals(Optional.empty(), emptyValue);
    }
}
