// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR4B
// public Optional<String> getUrl()
public class ValueSetAccessorR4B_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        // arrange: a mocked cache plus a R4B ValueSet carrying a canonical url
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        String expectedUrl = "http://example.org/fhir/ValueSet/test-value-set";

        ValueSet valueSet = new ValueSet();
        valueSet.setUrl(expectedUrl);

        // act
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, valueSet);
        Optional<String> url = accessor.getUrl();

        // assert
        assertNotNull("getUrl() must never return null", url);
        assertTrue("the url of the wrapped ValueSet must be present", url.isPresent());
        assertEquals(expectedUrl, url.get());
        assertThat(url, Matchers.equalTo(Optional.of(expectedUrl)));
    }
}
