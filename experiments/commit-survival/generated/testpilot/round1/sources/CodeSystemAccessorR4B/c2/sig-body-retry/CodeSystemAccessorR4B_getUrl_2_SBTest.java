// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r4b.model.CodeSystem;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4B
// public Optional<String> getUrl()
// @Override
//     public Optional<String> getUrl() {
//         if (this.codeSystem.hasUrl()) {
//             return Optional.of(this.codeSystem.getUrl());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CodeSystemAccessorR4B_getUrl_2_SBTest {

    @Test
    public void testGetUrl() {
        // --- case 1: the wrapped CodeSystem carries a url -------------------
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://example.org/fhir/CodeSystem/test-system");

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        Optional<String> url = accessor.getUrl();

        assertNotNull("getUrl() must never return null", url);
        assertThat(url, Matchers.is(Optional.of("http://example.org/fhir/CodeSystem/test-system")));
        assertTrue("the url of the wrapped resource must be returned", url.isPresent());
        assertEquals("http://example.org/fhir/CodeSystem/test-system", url.get());

        // --- case 2: the wrapped CodeSystem has no url ----------------------
        CodeSystem withoutUrl = new CodeSystem();
        assertFalse("precondition: no url set", withoutUrl.hasUrl());

        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);
        CodeSystemAccessorR4B emptyAccessor = new CodeSystemAccessorR4B(emptyCache, withoutUrl);

        Optional<String> emptyUrl = emptyAccessor.getUrl();

        assertNotNull("getUrl() must never return null", emptyUrl);
        assertThat(emptyUrl, Matchers.is(Optional.<String>empty()));
        assertFalse("an empty Optional is expected when no url is set", emptyUrl.isPresent());
    }
}
