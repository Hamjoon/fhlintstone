// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.StructureDefinition;

import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<String> getUrl()
public class StructureDefinitionAccessorR4_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        final String expectedUrl = "http://example.org/StructureDefinition/test-profile";

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // a StructureDefinition without an url must result in an empty Optional
        StructureDefinition withoutUrl = new StructureDefinition();
        StructureDefinitionAccessorR4 accessorWithoutUrl = new StructureDefinitionAccessorR4(cache, withoutUrl);

        Optional<String> emptyResult = accessorWithoutUrl.getUrl();
        assertNotNull("getUrl() must never return null", emptyResult);
        assertFalse("getUrl() must be empty when no url is defined", emptyResult.isPresent());

        // a StructureDefinition with an url must result in an Optional containing that url
        StructureDefinition withUrl = new StructureDefinition();
        withUrl.setUrl(expectedUrl);
        StructureDefinitionAccessorR4 accessorWithUrl = new StructureDefinitionAccessorR4(cache, withUrl);

        Optional<String> result = accessorWithUrl.getUrl();
        assertNotNull("getUrl() must never return null", result);
        assertTrue("getUrl() must be present when an url is defined", result.isPresent());
        assertThat(result.get(), Matchers.equalTo(expectedUrl));
    }
}
