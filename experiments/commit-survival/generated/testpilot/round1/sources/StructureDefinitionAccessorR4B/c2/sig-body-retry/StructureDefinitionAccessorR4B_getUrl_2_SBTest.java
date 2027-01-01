// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class StructureDefinitionAccessorR4B_getUrl_2_SBTest {

    @Test
    public void testGetUrl() {
        final String expectedUrl = "http://hl7.org/fhir/StructureDefinition/patient";

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // a StructureDefinition that carries a url -> accessor must return it
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(expectedUrl);

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(cache, structureDefinition);

        Optional<String> url = accessor.getUrl();

        assertThat(url, Matchers.not(Matchers.nullValue()));
        assertTrue("expected a present Optional<String>", url.isPresent());
        assertEquals(expectedUrl, url.get());

        // a StructureDefinition without a url -> accessor must return Optional.empty()
        StructureDefinition structureDefinitionWithoutUrl = new StructureDefinition();
        assertFalse("precondition: the model must not report a url",
                structureDefinitionWithoutUrl.hasUrl());

        StructureDefinitionAccessorR4B emptyAccessor =
                new StructureDefinitionAccessorR4B(cache, structureDefinitionWithoutUrl);

        Optional<String> emptyUrl = emptyAccessor.getUrl();

        assertThat(emptyUrl, Matchers.not(Matchers.nullValue()));
        assertFalse("expected an empty Optional<String>", emptyUrl.isPresent());
        assertEquals(Optional.empty(), emptyUrl);
    }
}
