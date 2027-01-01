package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.StructureDefinition;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

public class StructureDefinitionAccessorR4B_getUrl_2_SBTest {

    @Test
    public void testGetUrl() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the structure definition carries a url -------------------
        StructureDefinition definition = new StructureDefinition();
        definition.setUrl("http://hl7.org/fhir/StructureDefinition/Patient");

        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(cache, definition);

        Optional<String> url = accessor.getUrl();

        assertNotNull("getUrl() must never return null", url);
        assertTrue("a defined url must be wrapped in an Optional", url.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/Patient", url.get());
        assertThat(url, Matchers.equalTo(Optional.of("http://hl7.org/fhir/StructureDefinition/Patient")));

        // --- case 2: no url is defined -> Optional.empty() --------------------
        StructureDefinition definitionWithoutUrl = new StructureDefinition();
        assertFalse("precondition: no url set", definitionWithoutUrl.hasUrl());

        StructureDefinitionAccessorR4B accessorWithoutUrl =
                new StructureDefinitionAccessorR4B(cache, definitionWithoutUrl);

        Optional<String> noUrl = accessorWithoutUrl.getUrl();

        assertNotNull("getUrl() must never return null", noUrl);
        assertFalse("an undefined url must result in an empty Optional", noUrl.isPresent());
        assertThat(noUrl, Matchers.<Optional<String>>equalTo(Optional.<String>empty()));
    }
}
