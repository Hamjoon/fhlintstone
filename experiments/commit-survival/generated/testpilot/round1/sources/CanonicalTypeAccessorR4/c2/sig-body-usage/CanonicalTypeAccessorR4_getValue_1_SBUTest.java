// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class CanonicalTypeAccessorR4_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // given: an accessor wrapping an (initially empty) CanonicalType
        final CanonicalType canonicalType = new CanonicalType();
        final CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(canonicalType);

        // sanity check of the fixture: nothing is set yet
        assertFalse("fixture must start without a value", canonicalType.hasValue());

        // when: the value is requested although the canonical type is empty
        final Optional<String> emptyResult = accessor.getValue();

        // then: no value is available -> Optional.empty()
        assertNotNull("getValue() must never return null", emptyResult);
        assertTrue("empty canonical type must result in an empty Optional", emptyResult.isEmpty());
        assertEquals(Optional.empty(), emptyResult);

        // when: the canonical type is populated afterwards
        final String expected = "http://example.com/ValueSet/example";
        canonicalType.setValue(expected);

        assertTrue("fixture must now carry a value", canonicalType.hasValue());
        final Optional<String> populatedResult = accessor.getValue();

        // then: the wrapped value is returned inside an Optional
        assertNotNull("getValue() must never return null", populatedResult);
        assertTrue("populated canonical type must result in a present Optional", populatedResult.isPresent());
        assertEquals(expected, populatedResult.get());
        assertEquals(Optional.of(expected), populatedResult);
    }
}
