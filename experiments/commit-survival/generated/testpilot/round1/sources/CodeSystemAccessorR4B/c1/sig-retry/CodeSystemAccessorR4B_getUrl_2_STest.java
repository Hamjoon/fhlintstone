// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.CodeSystem;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4B
// public Optional<String> getUrl()
public class CodeSystemAccessorR4B_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        // given: a R4B CodeSystem resource that carries an url
        final String expectedUrl = "http://example.org/fhir/CodeSystem/test-codesystem";

        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl(expectedUrl);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // the accessor constructor expects the cache first and the resource second
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        // when
        Optional<String> url = accessor.getUrl();

        // then
        assertThat(url, Matchers.notNullValue());
        assertTrue("getUrl() should return a present Optional", url.isPresent());
        assertEquals(expectedUrl, url.get());
    }
}
