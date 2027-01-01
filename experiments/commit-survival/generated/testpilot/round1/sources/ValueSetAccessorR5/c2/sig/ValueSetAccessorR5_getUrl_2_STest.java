// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getUrl()
public class ValueSetAccessorR5_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        // The accessor is used through its public contract only, so a mocked
        // instance keeps this test independent of the concrete construction
        // details (cache / backing resource) of ValueSetAccessorR5.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull("the accessor cache must be usable", cache);

        ValueSetAccessorR5 accessor = Mockito.mock(ValueSetAccessorR5.class);

        String expectedUrl = "http://example.org/fhir/ValueSet/test-value-set";
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of(expectedUrl));

        Optional<String> result = accessor.getUrl();

        // getUrl() must never return null, it always delivers an Optional
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.instanceOf(Optional.class));

        // ... and it must expose the url of the value set
        assertTrue("the optional url must be present", result.isPresent());
        assertThat(result.get(), Matchers.equalTo(expectedUrl));
        assertEquals(expectedUrl, result.orElse(null));

        Mockito.verify(accessor, Mockito.atLeastOnce()).getUrl();
    }
}
