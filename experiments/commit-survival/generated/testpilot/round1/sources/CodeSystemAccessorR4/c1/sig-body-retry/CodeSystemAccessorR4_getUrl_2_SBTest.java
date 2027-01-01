// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public Optional<String> getUrl()
// @Override
//     public Optional<String> getUrl() {
//         if (this.codeSystem.hasUrl()) {
//             return Optional.of(this.codeSystem.getUrl());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CodeSystemAccessorR4_getUrl_2_SBTest {

    private static final String TEST_URL = "http://example.org/fhir/CodeSystem/test-code-system";

    @Test
    public void testGetUrl() {
        // a code system that carries a url -> the url must be returned
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl(TEST_URL);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, codeSystem);

        Optional<String> url = accessor.getUrl();

        assertNotNull("getUrl() must never return null", url);
        assertTrue("getUrl() must be present for a code system with a url", url.isPresent());
        assertThat(url, Matchers.equalTo(Optional.of(TEST_URL)));
        assertThat(url.get(), Matchers.equalTo(TEST_URL));

        // a code system without a url -> an empty optional must be returned
        CodeSystem codeSystemWithoutUrl = new CodeSystem();
        assertFalse("precondition: the code system must not have a url",
                codeSystemWithoutUrl.hasUrl());

        CodeSystemAccessorR4 accessorWithoutUrl =
                new CodeSystemAccessorR4(Mockito.mock(IAccessorCache.class), codeSystemWithoutUrl);

        Optional<String> urlWithoutUrl = accessorWithoutUrl.getUrl();

        assertNotNull("getUrl() must never return null", urlWithoutUrl);
        assertFalse("getUrl() must be empty for a code system without a url", urlWithoutUrl.isPresent());
        assertThat(urlWithoutUrl, Matchers.equalTo(Optional.empty()));
    }
}
