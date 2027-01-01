// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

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

    @Test
    public void testGetUrl() {
        final String expectedUrl = "http://example.org/fhir/CodeSystem/test-codesystem";

        // Case 1: the wrapped CodeSystem has a url -> Optional.of(url)
        CodeSystem codeSystemWithUrl = new CodeSystem();
        codeSystemWithUrl.setUrl(expectedUrl);

        // The constructor signature is CodeSystemAccessorR4(IAccessorCache, CodeSystem).
        // getUrl() does not touch the cache, so a null cache is sufficient here.
        CodeSystemAccessorR4 accessorWithUrl = new CodeSystemAccessorR4(null, codeSystemWithUrl);

        Optional<String> resultWithUrl = accessorWithUrl.getUrl();

        assertNotNull("getUrl() must never return null", resultWithUrl);
        assertTrue("getUrl() must be present when the CodeSystem has a url", resultWithUrl.isPresent());
        assertEquals(expectedUrl, resultWithUrl.get());

        // Case 2: the wrapped CodeSystem has no url -> Optional.empty()
        CodeSystem codeSystemWithoutUrl = new CodeSystem();
        assertFalse("precondition: the CodeSystem must not have a url",
                codeSystemWithoutUrl.hasUrl());

        CodeSystemAccessorR4 accessorWithoutUrl = new CodeSystemAccessorR4(null, codeSystemWithoutUrl);

        Optional<String> resultWithoutUrl = accessorWithoutUrl.getUrl();

        assertNotNull("getUrl() must never return null", resultWithoutUrl);
        assertFalse("getUrl() must be empty when the CodeSystem has no url",
                resultWithoutUrl.isPresent());
    }
}
