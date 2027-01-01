// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ValueSetAccessorR4
// public Optional<String> getUrl()
public class ValueSetAccessorR4_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        final String expectedUrl = "http://hl7.org/fhir/ValueSet/example-value-set";

        ValueSet valueSet = new ValueSet();
        valueSet.setUrl(expectedUrl);

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(accessorCache, valueSet);

        Optional<String> url = accessor.getUrl();

        assertThat(url, Matchers.not(Matchers.nullValue()));
        assertTrue("getUrl() should return a present Optional when the URL is set", url.isPresent());
        assertEquals(expectedUrl, url.get());
    }
}
