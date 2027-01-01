package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet;

import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getUrl()
// @Override
//     public Optional<String> getUrl() {
//         if (this.valueSet.hasUrl()) {
//             return Optional.of(this.valueSet.getUrl());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ValueSetAccessorR5_getUrl_2_SBTest {

    @Test
    public void testGetUrl() {
        final String expectedUrl = "https://example.org/fhir/ValueSet/test-value-set";

        // Case 1: the wrapped ValueSet carries a url -> Optional.of(url)
        ValueSet valueSetWithUrl = new ValueSet();
        valueSetWithUrl.setUrl(expectedUrl);

        ValueSetAccessorR5 accessorWithUrl = new ValueSetAccessorR5(valueSetWithUrl);

        Optional<String> resultWithUrl = accessorWithUrl.getUrl();

        assertNotNull("getUrl() must never return null", resultWithUrl);
        assertTrue("getUrl() must be present when the value set has a url", resultWithUrl.isPresent());
        assertEquals(expectedUrl, resultWithUrl.get());
        assertThat(resultWithUrl, Matchers.equalTo(Optional.of(expectedUrl)));

        // Case 2: the wrapped ValueSet has no url -> Optional.empty()
        ValueSet valueSetWithoutUrl = new ValueSet();

        ValueSetAccessorR5 accessorWithoutUrl = new ValueSetAccessorR5(valueSetWithoutUrl);

        Optional<String> resultWithoutUrl = accessorWithoutUrl.getUrl();

        assertNotNull("getUrl() must never return null", resultWithoutUrl);
        assertFalse("getUrl() must be empty when the value set has no url", resultWithoutUrl.isPresent());
        assertThat(resultWithoutUrl, Matchers.equalTo(Optional.<String>empty()));
    }
}
