// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getUrl()
public class StructureDefinitionAccessorR5_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        // Given a StructureDefinition carrying a canonical URL
        final String expectedUrl = "http://hl7.org/fhir/StructureDefinition/Patient";

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(expectedUrl);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // The accessor expects the cache first and the wrapped resource second
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        // When the URL is requested through the accessor
        Optional<String> url = accessor.getUrl();

        // Then the wrapped URL is returned, unwrapped inside the Optional
        assertThat(url, Matchers.notNullValue());
        assertThat(url.isPresent(), Matchers.is(true));
        assertThat(url.get(), Matchers.equalTo(expectedUrl));
        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.of(expectedUrl)));

        // The accessor must not touch the cache while resolving the URL
        Mockito.verifyNoInteractions(cache);
    }
}
