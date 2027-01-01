// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.CanonicalTypeAccessorR5
// public Optional<String> getValue()
public class CanonicalTypeAccessorR5_getValue_1_STest {

    private static final String CANONICAL_URL = "http://example.org/fhir/ValueSet/example";

    @Test
    public void testGetValue() {
        // given: a canonical element carrying a value
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(CANONICAL_URL);

        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(canonicalType);

        // when: the value is requested
        Optional<String> value = accessor.getValue();

        // then: the value is handed out wrapped in an Optional (never null)
        assertNotNull("getValue() must always return an Optional", value);
        assertTrue("the canonical value must be present", value.isPresent());
        assertThat(value, equalTo(Optional.of(CANONICAL_URL)));

        // and: an element without a value yields an empty Optional
        CanonicalTypeAccessorR5 emptyAccessor = new CanonicalTypeAccessorR5(new CanonicalType());

        Optional<String> emptyValue = emptyAccessor.getValue();

        assertNotNull("getValue() must always return an Optional", emptyValue);
        assertFalse("an unset canonical element must not deliver a value", emptyValue.isPresent());
    }
}
