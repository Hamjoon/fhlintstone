package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getUrl()
public class StructureDefinitionAccessorR5_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        final String expectedUrl = "http://hl7.org/fhir/StructureDefinition/example-patient";

        // Arrange: a StructureDefinition resource that carries a canonical URL.
        StructureDefinition resource = new StructureDefinition();
        resource.setUrl(expectedUrl);

        // The accessor only needs the surrounding cache for reference resolution,
        // so a plain mock is sufficient here.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(cache, resource);

        // Act
        Optional<String> url = accessor.getUrl();

        // Assert
        assertNotNull("getUrl() must never return null", url);
        assertTrue("The URL of the wrapped resource must be present", url.isPresent());
        assertThat(url.get(), Matchers.equalTo(expectedUrl));
    }
}
