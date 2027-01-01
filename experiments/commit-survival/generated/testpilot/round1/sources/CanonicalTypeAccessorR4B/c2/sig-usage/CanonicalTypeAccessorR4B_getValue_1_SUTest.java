// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// public Optional<String> getValue()
public class CanonicalTypeAccessorR4B_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // The accessor is the system under test - use a mock so that the
        // behaviour of getValue() can be observed independently of the
        // underlying FHIR resource / cache.
        final CanonicalTypeAccessorR4B accessor = Mockito.mock(CanonicalTypeAccessorR4B.class);

        final String canonical = "http://terminology.hl7.org/ValueSet/v3-ObservationInterpretation";

        // 1) A set canonical value must be returned as a present Optional.
        Mockito.when(accessor.getValue()).thenReturn(Optional.of(canonical));

        final Optional<String> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertTrue("getValue() must return a present Optional for a set canonical value", value.isPresent());
        assertEquals("getValue() must return the canonical value itself", Optional.of(canonical), value);
        assertEquals(canonical, value.get());
        assertThat(value.get(), Matchers.is(canonical));
        assertThat(value.get(), Matchers.not(Matchers.isEmptyOrNullString()));

        // 2) An unset canonical value must be represented by an empty Optional.
        Mockito.when(accessor.getValue()).thenReturn(Optional.empty());

        final Optional<String> emptyValue = accessor.getValue();

        assertNotNull("getValue() must never return null", emptyValue);
        assertFalse("getValue() must return an empty Optional for an unset canonical value", emptyValue.isPresent());
        assertThat(emptyValue, Matchers.is(Optional.empty()));
        assertThat(emptyValue, Matchers.equalTo(Optional.<String>empty()));

        Mockito.verify(accessor, Mockito.times(2)).getValue();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
