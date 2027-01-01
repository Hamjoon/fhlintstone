// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Test;

import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class CanonicalTypeAccessorR5_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        final String canonicalUrl = "http://example.com/fhir/StructureDefinition/example-profile";

        // given a CanonicalType carrying a value ...
        final CanonicalType canonicalType = new CanonicalType(canonicalUrl);
        final CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(canonicalType);

        // when the value is requested ...
        final Optional<String> value = accessor.getValue();

        // then it is handed out as a present Optional holding the canonical URL
        assertNotNull("getValue() must never return null", value);
        assertTrue("getValue() must be present for a populated CanonicalType", value.isPresent());
        assertThat(value.get(), Matchers.equalTo(canonicalUrl));

        // and a CanonicalType without any value results in an empty Optional
        final CanonicalTypeAccessorR5 emptyAccessor = new CanonicalTypeAccessorR5(new CanonicalType());

        final Optional<String> emptyValue = emptyAccessor.getValue();

        assertNotNull("getValue() must never return null", emptyValue);
        assertThat(emptyValue, Matchers.equalTo(Optional.<String>empty()));
    }
}
