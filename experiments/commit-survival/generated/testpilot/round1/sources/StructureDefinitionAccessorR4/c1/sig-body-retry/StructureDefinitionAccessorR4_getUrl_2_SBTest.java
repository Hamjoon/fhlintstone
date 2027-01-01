package de.fhlintstone.accessors.model;

import java.util.Optional;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4_getUrl_2_SBTest {

    @Test
    public void testGetUrl() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Case 1: the underlying StructureDefinition carries a url -> Optional.of(url)
        String expectedUrl = "http://hl7.org/fhir/StructureDefinition/patient";
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(expectedUrl);

        // The accessor constructor expects the cache first and the element second.
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, structureDefinition);

        Optional<String> result = accessor.getUrl();

        assertNotNull("getUrl() must never return null", result);
        assertTrue("url must be present when the StructureDefinition has a url", result.isPresent());
        assertThat(result.get(), Matchers.equalTo(expectedUrl));
        assertThat(result, Matchers.equalTo(Optional.of(expectedUrl)));

        // Case 2: no url set -> Optional.empty()
        StructureDefinition withoutUrl = new StructureDefinition();
        StructureDefinitionAccessorR4 emptyAccessor = new StructureDefinitionAccessorR4(cache, withoutUrl);

        Optional<String> emptyResult = emptyAccessor.getUrl();

        assertNotNull("getUrl() must never return null", emptyResult);
        assertFalse("url must not be present when the StructureDefinition has no url", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
    }
}
