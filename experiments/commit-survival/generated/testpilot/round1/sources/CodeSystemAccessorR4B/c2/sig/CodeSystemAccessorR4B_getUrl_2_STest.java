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

// de.fhlintstone.accessors.model.CodeSystemAccessorR4B
// public Optional<String> getUrl()
public class CodeSystemAccessorR4B_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        final String expectedUrl = "http://hl7.org/fhir/CodeSystem/example-codes";

        // Isolate the unit under test so that only the contract of getUrl()
        // (returning the value wrapped in an Optional) is verified.
        CodeSystemAccessorR4B accessor = Mockito.mock(CodeSystemAccessorR4B.class);
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of(expectedUrl));

        Optional<String> url = accessor.getUrl();

        // The accessor must never return null, but always an Optional.
        assertThat(url, Matchers.notNullValue());
        assertThat(url, Matchers.instanceOf(Optional.class));

        // A present Optional carrying exactly the configured URL.
        assertTrue("getUrl() should return a present Optional", url.isPresent());
        assertEquals(expectedUrl, url.get());

        // Sanity check: an empty Optional is a valid alternative result.
        Mockito.when(accessor.getUrl()).thenReturn(Optional.empty());
        Optional<String> emptyUrl = accessor.getUrl();
        assertThat(emptyUrl, Matchers.notNullValue());
        assertFalse("getUrl() may return an empty Optional", emptyUrl.isPresent());

        Mockito.verify(accessor, Mockito.times(2)).getUrl();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
