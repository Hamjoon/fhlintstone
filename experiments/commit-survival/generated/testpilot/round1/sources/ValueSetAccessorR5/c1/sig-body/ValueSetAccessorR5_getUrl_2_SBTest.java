// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import de.fhlintstone.accessors.model.ValueSetAccessorR5;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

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
        // given: a value set that carries an url
        final String expectedUrl = "http://example.org/fhir/ValueSet/test-value-set";
        ValueSet valueSetWithUrl = new ValueSet();
        valueSetWithUrl.setUrl(expectedUrl);

        ValueSetAccessorR5 accessorWithUrl = new ValueSetAccessorR5(valueSetWithUrl);

        // when
        Optional<String> actualUrl = accessorWithUrl.getUrl();

        // then: the url is wrapped in a present Optional
        assertNotNull("getUrl() must never return null", actualUrl);
        assertTrue("getUrl() must be present when the value set has an url", actualUrl.isPresent());
        assertThat(actualUrl.get(), is(equalTo(expectedUrl)));
        assertThat(actualUrl, is(Optional.of(expectedUrl)));

        // and: a value set without an url results in an empty Optional
        ValueSet valueSetWithoutUrl = new ValueSet();
        assertFalse("precondition: the value set must not have an url", valueSetWithoutUrl.hasUrl());

        ValueSetAccessorR5 accessorWithoutUrl = new ValueSetAccessorR5(valueSetWithoutUrl);

        Optional<String> emptyUrl = accessorWithoutUrl.getUrl();

        assertNotNull("getUrl() must never return null", emptyUrl);
        assertThat(emptyUrl, is(Matchers.<String>empty()));
        assertThat(emptyUrl, is(Optional.empty()));
        assertFalse(emptyUrl.isPresent());
    }
}
