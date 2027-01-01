package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class StructureDefinitionAccessorR4B_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        final String expectedUrl = "http://hl7.org/fhir/StructureDefinition/patient";

        StructureDefinition resource = new StructureDefinition();
        resource.setUrl(expectedUrl);

        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(resource);

        Optional<String> actualUrl = accessor.getUrl();

        assertTrue("getUrl() must return a present value when the resource defines a url",
                actualUrl.isPresent());
        assertThat(actualUrl, Matchers.equalTo(Optional.of(expectedUrl)));
        assertEquals(expectedUrl, actualUrl.get());
    }
}
