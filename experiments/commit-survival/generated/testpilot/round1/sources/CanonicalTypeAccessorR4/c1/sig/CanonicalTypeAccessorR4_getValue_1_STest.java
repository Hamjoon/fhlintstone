// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.CanonicalTypeAccessorR4
// public Optional<String> getValue()
public class CanonicalTypeAccessorR4_getValue_1_STest {

    @Test
    public void testGetValue() {
        final String canonicalUrl = "http://example.org/fhir/StructureDefinition/example-profile";

        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(canonicalUrl);

        Optional<String> result = accessor.getValue();

        // getValue() must never hand back a bare null - it always wraps the value in an Optional
        assertThat("getValue() returned null instead of an Optional",
                result, Matchers.notNullValue());

        // the wrapped value must be the canonical URL that was handed to the accessor
        assertTrue("getValue() did not return a present Optional", result.isPresent());
        assertEquals(canonicalUrl, result.get());

        // repeated calls have to stay stable/idempotent
        assertEquals(result, accessor.getValue());
    }
}
