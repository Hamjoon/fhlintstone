// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CanonicalTypeAccessorR4_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // --- Case 1: the wrapped CanonicalType carries a value -------------------
        final String expectedUrl = "http://example.org/fhir/StructureDefinition/example-profile";
        final CanonicalType populatedCanonicalType = new CanonicalType(expectedUrl);

        final CanonicalTypeAccessorR4 populatedAccessor =
                new CanonicalTypeAccessorR4(populatedCanonicalType);

        final Optional<String> populatedResult = populatedAccessor.getValue();

        assertNotNull("getValue() must never return null", populatedResult);
        assertTrue("getValue() must be present for a populated CanonicalType", populatedResult.isPresent());
        assertEquals(expectedUrl, populatedResult.get());
        assertThat(populatedResult.get(), is(equalTo(expectedUrl)));

        // --- Case 2: the wrapped CanonicalType is empty --------------------------
        final CanonicalType emptyCanonicalType = new CanonicalType();
        assertFalse("Sanity check: the fixture must not carry a value", emptyCanonicalType.hasValue());

        final CanonicalTypeAccessorR4 emptyAccessor =
                new CanonicalTypeAccessorR4(emptyCanonicalType);

        final Optional<String> emptyResult = emptyAccessor.getValue();

        assertNotNull("getValue() must never return null", emptyResult);
        assertFalse("getValue() must be empty for an unpopulated CanonicalType", emptyResult.isPresent());
        assertThat(emptyResult, is(Optional.empty()));
    }
}
