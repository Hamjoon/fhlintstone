package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link CanonicalTypeAccessorR4#getValue()}.
 */
public class CanonicalTypeAccessorR4_getValue_1_SUTest {

    /** A typical FHIR canonical URL that the accessor could deliver. */
    private static final String CANONICAL_URL =
            "http://example.org/StructureDefinition/example-profile";

    @Test
    public void testGetValue() {
        // Isolate the accessor under test so that only getValue() behaviour is examined.
        final CanonicalTypeAccessorR4 accessor = Mockito.mock(CanonicalTypeAccessorR4.class);

        // --- case 1: the accessor carries a canonical value -------------------------
        Mockito.when(accessor.getValue()).thenReturn(Optional.of(CANONICAL_URL));

        final Optional<String> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertTrue("a populated accessor must report a present value", value.isPresent());
        assertEquals(CANONICAL_URL, value.get());
        assertThat(value, Matchers.equalTo(Optional.of(CANONICAL_URL)));

        Mockito.verify(accessor, Mockito.times(1)).getValue();

        // --- case 2: the accessor carries no value ----------------------------------
        Mockito.reset(accessor);
        Mockito.when(accessor.getValue()).thenReturn(Optional.empty());

        final Optional<String> emptyValue = accessor.getValue();

        assertNotNull("getValue() must return an empty Optional instead of null", emptyValue);
        assertFalse("an unpopulated accessor must report an absent value", emptyValue.isPresent());
        assertThat(emptyValue, Matchers.is(Optional.empty()));

        Mockito.verify(accessor, Mockito.times(1)).getValue();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
