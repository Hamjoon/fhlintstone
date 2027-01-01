// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.CodeSystem;

import java.util.Optional;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.equalTo;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public Optional<String> getUrl()
public class CodeSystemAccessorR4_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        // given: an R4 CodeSystem resource that carries a canonical URL
        final String expectedUrl = "http://hl7.org/fhir/CodeSystem/test-code-system";

        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("test-code-system");
        codeSystem.setUrl(expectedUrl);

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // the accessor expects the cache first and the resource second
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(accessorCache, codeSystem);

        // when
        Optional<String> url = accessor.getUrl();

        // then
        assertThat("getUrl() must never return null", url, is(notNullValue()));
        assertThat("getUrl() must be present for a resource with a URL", url.isPresent(), is(true));
        assertThat(url.get(), is(equalTo(expectedUrl)));
        assertEquals(expectedUrl, url.get());

        // the accessor must not modify the underlying resource
        assertEquals(expectedUrl, codeSystem.getUrl());

        // the cache is only used for lazy resolution and must not be touched here
        Mockito.verifyNoInteractions(accessorCache);
    }
}
