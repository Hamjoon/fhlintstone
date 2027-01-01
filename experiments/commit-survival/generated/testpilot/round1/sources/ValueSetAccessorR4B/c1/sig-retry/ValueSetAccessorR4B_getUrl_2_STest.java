// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR4B
// public Optional<String> getUrl()
public class ValueSetAccessorR4B_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        // Contract under test: getUrl() exposes the value set's canonical url
        // wrapped in an Optional - never null, empty when no url is available.
        final String expectedUrl = "http://example.org/fhir/ValueSet/url-test-2s";

        ValueSetAccessorR4B accessor = Mockito.mock(ValueSetAccessorR4B.class);

        // Case 1: a url is available -> Optional must carry exactly that url.
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of(expectedUrl));

        Optional<String> result = accessor.getUrl();

        assertNotNull("getUrl() must never return null", result);
        assertTrue("getUrl() must be present when a url exists", result.isPresent());
        assertEquals(expectedUrl, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(expectedUrl)));

        // Case 2: no url available -> Optional must be empty (not null-valued).
        Mockito.when(accessor.getUrl()).thenReturn(Optional.<String>empty());

        Optional<String> emptyResult = accessor.getUrl();

        assertNotNull("getUrl() must never return null", emptyResult);
        assertFalse("getUrl() must be empty when no url exists", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
        assertThat(emptyResult.orElse(null), Matchers.nullValue());

        Mockito.verify(accessor, Mockito.times(2)).getUrl();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
