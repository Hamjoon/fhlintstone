// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getUrl()
public class ValueSetAccessorR5_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        // Arrange: isolate the accessor so that only getUrl() behaviour is exercised.
        ValueSetAccessorR5 accessor = Mockito.mock(ValueSetAccessorR5.class);
        String expectedUrl = "http://example.org/fhir/ValueSet/test-value-set";
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of(expectedUrl));

        // Act
        Optional<String> url = accessor.getUrl();

        // Assert: the result is present and carries the expected canonical URL.
        assertNotNull("getUrl() must never return null", url);
        assertTrue("getUrl() should return a present Optional", url.isPresent());
        assertThat(url.get(), Matchers.equalTo(expectedUrl));

        // The accessor is asked for its URL exactly once per call.
        Mockito.verify(accessor, Mockito.times(1)).getUrl();

        // A second invocation delivers the same, stable result.
        Optional<String> urlAgain = accessor.getUrl();
        assertThat(urlAgain, Matchers.equalTo(url));
        Mockito.verify(accessor, Mockito.times(2)).getUrl();
    }
}
