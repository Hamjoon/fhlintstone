// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ValueSetAccessorR4B
// public Optional<String> getUrl()
// @Override
//     public Optional<String> getUrl() {
//         if (this.valueSet.hasUrl()) {
//             return Optional.of(this.valueSet.getUrl());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ValueSetAccessorR4B_getUrl_2_SBTest {

    @Test
    public void testGetUrl() {
        // given: a ValueSet that carries a url
        String expectedUrl = "http://example.org/fhir/ValueSet/test-url";
        ValueSet valueSetWithUrl = new ValueSet();
        valueSetWithUrl.setUrl(expectedUrl);
        assertTrue("Precondition failed: the ValueSet should report a url.", valueSetWithUrl.hasUrl());

        ValueSetAccessorR4B accessorWithUrl = new ValueSetAccessorR4B(valueSetWithUrl);

        // when
        Optional<String> actualUrl = accessorWithUrl.getUrl();

        // then: the url is wrapped into a present Optional
        assertNotNull("getUrl() must never return null.", actualUrl);
        assertThat(actualUrl.isPresent(), Matchers.is(true));
        assertEquals(expectedUrl, actualUrl.get());

        // given: a ValueSet without any url
        ValueSet valueSetWithoutUrl = new ValueSet();
        assertFalse("Precondition failed: the ValueSet should not report a url.", valueSetWithoutUrl.hasUrl());

        ValueSetAccessorR4B accessorWithoutUrl = new ValueSetAccessorR4B(valueSetWithoutUrl);

        // when
        Optional<String> emptyUrl = accessorWithoutUrl.getUrl();

        // then: an empty Optional is returned
        assertNotNull("getUrl() must never return null.", emptyUrl);
        assertThat(emptyUrl.isPresent(), Matchers.is(false));
        assertThat(emptyUrl, Matchers.is(Optional.empty()));
    }
}
