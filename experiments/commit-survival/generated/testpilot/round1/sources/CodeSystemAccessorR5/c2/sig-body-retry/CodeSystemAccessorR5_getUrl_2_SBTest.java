// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public Optional<String> getUrl()
// @Override
//     public Optional<String> getUrl() {
//         if (this.codeSystem.hasUrl()) {
//             return Optional.of(this.codeSystem.getUrl());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CodeSystemAccessorR5_getUrl_2_SBTest {

    @Test
    public void testGetUrl() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Case 1: the wrapped code system does carry a url -> Optional with that url
        final CodeSystem codeSystemWithUrl = new CodeSystem();
        final String expectedUrl = "http://example.org/fhir/CodeSystem/test";
        codeSystemWithUrl.setUrl(expectedUrl);

        final CodeSystemAccessorR5 accessorWithUrl =
                new CodeSystemAccessorR5(cache, codeSystemWithUrl);

        final Optional<String> resultWithUrl = accessorWithUrl.getUrl();
        assertNotNull("getUrl() must never return null", resultWithUrl);
        assertTrue("getUrl() must be present when the code system has a url",
                resultWithUrl.isPresent());
        assertThat(resultWithUrl, Matchers.equalTo(Optional.of(expectedUrl)));
        assertEquals(expectedUrl, resultWithUrl.get());

        // Case 2: the wrapped code system carries no url -> Optional.empty()
        final CodeSystem codeSystemWithoutUrl = new CodeSystem();
        assertFalse("precondition: the code system must not have a url",
                codeSystemWithoutUrl.hasUrl());

        final CodeSystemAccessorR5 accessorWithoutUrl =
                new CodeSystemAccessorR5(cache, codeSystemWithoutUrl);

        final Optional<String> resultWithoutUrl = accessorWithoutUrl.getUrl();
        assertNotNull("getUrl() must never return null", resultWithoutUrl);
        assertFalse("getUrl() must be empty when the code system has no url",
                resultWithoutUrl.isPresent());
        assertThat(resultWithoutUrl, Matchers.equalTo(Optional.<String>empty()));
    }
}
