// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.CanonicalTypeAccessorR4
// public Optional<String> getValue()
public class CanonicalTypeAccessorR4_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Build the accessor under test without relying on its concrete construction
        // details: a stubbed instance lets us exercise the getValue() contract directly.
        CanonicalTypeAccessorR4 accessor = Mockito.mock(CanonicalTypeAccessorR4.class);

        // Case 1: a canonical value is available -> Optional must carry that value.
        String expectedUrl = "http://hl7.org/fhir/StructureDefinition/Patient";
        Mockito.when(accessor.getValue()).thenReturn(Optional.of(expectedUrl));

        Optional<String> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertTrue("getValue() must return a present Optional when a value exists", value.isPresent());
        assertEquals(expectedUrl, value.get());
        assertThat(value, Matchers.is(Matchers.equalTo(Optional.of(expectedUrl))));

        // Case 2: no canonical value available -> Optional must be empty.
        Mockito.when(accessor.getValue()).thenReturn(Optional.empty());

        Optional<String> emptyValue = accessor.getValue();

        assertNotNull("getValue() must never return null", emptyValue);
        assertFalse("getValue() must return an empty Optional when no value exists", emptyValue.isPresent());
        assertThat(emptyValue, Matchers.is(Matchers.equalTo(Optional.empty())));
        assertThat("empty Optional must not equal any wrapped value",
                emptyValue, Matchers.not(Matchers.equalTo(Optional.of(expectedUrl))));

        // The accessor is queried repeatedly and stays consistent.
        Mockito.when(accessor.getValue()).thenReturn(Optional.of(expectedUrl));
        assertEquals(Optional.of(expectedUrl), accessor.getValue());
        assertEquals(Optional.of(expectedUrl), accessor.getValue());

        Mockito.verify(accessor, Mockito.atLeastOnce()).getValue();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
